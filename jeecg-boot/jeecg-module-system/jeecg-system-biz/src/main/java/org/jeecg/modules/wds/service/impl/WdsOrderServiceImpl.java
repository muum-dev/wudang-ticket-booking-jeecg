package org.jeecg.modules.wds.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.wds.constant.WdsConstants;
import org.jeecg.modules.wds.dto.WdsOrderItemDTO;
import org.jeecg.modules.wds.dto.WdsOrderPlaceDTO;
import org.jeecg.modules.wds.dto.WdsOrderQuery;
import org.jeecg.modules.wds.entity.WdsOrder;
import org.jeecg.modules.wds.entity.WdsOrderItem;
import org.jeecg.modules.wds.entity.WdsTicketSlot;
import org.jeecg.modules.wds.entity.WdsTicketType;
import org.jeecg.modules.wds.exception.WdsBusinessException;
import org.jeecg.modules.wds.mapper.WdsOrderItemMapper;
import org.jeecg.modules.wds.mapper.WdsOrderMapper;
import org.jeecg.modules.wds.mapper.WdsTicketSlotMapper;
import org.jeecg.modules.wds.mapper.WdsTicketTypeMapper;
import org.jeecg.modules.wds.service.IWdsOrderService;
import org.jeecg.modules.wds.util.WdsBizNoGenerator;
import org.jeecg.modules.wds.util.WdsOperatorUtil;
import org.jeecg.modules.wds.vo.WdsOrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 订单主表服务：B1 下单锁定、B2 支付确认、取消释放、B5 主子表分页查询。
 */
@Slf4j
@Service
public class WdsOrderServiceImpl extends ServiceImpl<WdsOrderMapper, WdsOrder> implements IWdsOrderService {

    private static final Pattern ID_CARD_PATTERN = Pattern.compile(WdsConstants.ID_CARD_REGEX);
    private static final Pattern PHONE_PATTERN = Pattern.compile(WdsConstants.PHONE_REGEX);

    @Autowired
    private WdsOrderItemMapper orderItemMapper;

    @Autowired
    private WdsTicketTypeMapper ticketTypeMapper;

    @Autowired
    private WdsTicketSlotMapper ticketSlotMapper;

    /**
     * B5 订单分页 + 主子表嵌套返回。
     * selectOrderPage 只对 wds_order 主表分页，orderItems 由 MyBatis 嵌套 select 按 orderId 带出
     * （WdsOrderItemMapper.selectItemsByOrderId 内部再 JOIN wds_ticket_type 取 type_name），
     * 避免一对多 JOIN 导致分页条数错乱。
     */
    @Override
    public IPage<WdsOrderVO> queryOrderPageWithItems(Page<WdsOrderVO> page, WdsOrderQuery query) {
        if (page == null) {
            page = new Page<>(1, 10);
        }
        IPage<WdsOrderVO> result = baseMapper.selectOrderPage(page, query);
        // 嵌套 select 已填充每条订单的 orderItems；这里做空集合兜底，前端可直接读取 record.orderItems.length
        if (result != null && result.getRecords() != null) {
            for (WdsOrderVO order : result.getRecords()) {
                if (order.getOrderItems() == null) {
                    order.setOrderItems(Collections.emptyList());
                }
            }
        }
        return result;
    }

    @Override
    public WdsOrderVO getOrderDetail(String id) {
        if (!StringUtils.hasText(id)) {
            return null;
        }
        return baseMapper.selectOrderDetail(id);
    }

    /**
     * B1 下单（锁定库存）。
     * 两阶段执行，全流程处于同一事务：
     *  1) 校验阶段：票种、库存批次、实名信息（姓名长度 / 18 位身份证）、同单重复证件、
     *     跨订单重复预约（同景点同票种同游玩日期同证件，有效订单内不可重复）；
     *  2) 锁定阶段：对每条票明细执行条件 UPDATE
     *     UPDATE wds_ticket_slot SET locked = locked + qty
     *     WHERE id = slotId AND status='1' AND capacity - sold - locked >= qty
     *     影响行数为 0 立即抛异常回滚；全部锁定成功后才写订单主表与票明细。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WdsOrderVO placeOrder(WdsOrderPlaceDTO dto) {
        if (dto == null || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new WdsBusinessException("至少选择一位游客");
        }
        if (dto.getItems().size() > 20) {
            throw new WdsBusinessException("单笔订单最多预订20张票");
        }
        String contactName = trimToNull(dto.getContactName());
        String contactPhone = trimToNull(dto.getContactPhone());
        if (contactName == null) {
            throw new WdsBusinessException("联系人姓名不能为空");
        }
        if (contactName.length() < WdsConstants.NAME_MIN_LENGTH || contactName.length() > WdsConstants.NAME_MAX_LENGTH) {
            throw new WdsBusinessException("联系人姓名长度应为" + WdsConstants.NAME_MIN_LENGTH + "-" + WdsConstants.NAME_MAX_LENGTH + "个字符");
        }
        if (contactPhone == null) {
            throw new WdsBusinessException("联系人手机号不能为空");
        }
        if (!PHONE_PATTERN.matcher(contactPhone).matches()) {
            throw new WdsBusinessException("联系人手机号格式不正确，应为11位大陆手机号");
        }

        final LocalDateTime now = LocalDateTime.now();
        final LocalDate today = now.toLocalDate();
        final String operator = WdsOperatorUtil.currentUsername();
        final String orderId = IdWorker.getIdStr();
        final String orderNo = WdsBizNoGenerator.nextOrderNo(now);

        // ============ 阶段 1：校验（全部通过后才开始扣减库存） ============
        List<PreparedOrderItem> prepared = new ArrayList<>(dto.getItems().size());
        // 同单去重：key = ticketTypeId + '|' + 身份证号，value = 首次出现的游客序号
        Map<String, Integer> seenInOrder = new HashMap<>();

        for (int i = 0; i < dto.getItems().size(); i++) {
            int rowNo = i + 1;
            WdsOrderItemDTO req = dto.getItems().get(i);
            WdsTicketType ticketType = ticketTypeMapper.selectById(req.getTicketTypeId());
            if (ticketType == null || !WdsConstants.YES.equals(ticketType.getStatus())) {
                throw new WdsBusinessException("第" + rowNo + "位游客选择的票种不存在或已停售");
            }

            // 含金顶套餐（include_jinding=1）或 SLOT 套餐必须选择时段并走条件 UPDATE 原子扣减；
            // 不含金顶的 GLOBAL 套餐不要求时段，按票种+日期解析全天库存池。
            boolean includeJinding = WdsConstants.YES.equals(ticketType.getIncludeJinding());
            boolean needSlot = WdsConstants.STOCK_SLOT.equals(ticketType.getStockMode()) || includeJinding;

            // 解析库存批次：SLOT/含金顶取前端所选时段；GLOBAL 不含金顶按票种+日期解析全天库存池
            WdsTicketSlot slot = resolveSlot(ticketType, req, today, rowNo, needSlot);
            LocalDate playDate = slot != null ? slot.getBizDate() : req.getBizDate();

            // 提前预订天数校验：advance_days=1 的套餐只能预订明天及以后的日期
            int advanceDays = ticketType.getAdvanceDays() == null ? 0 : ticketType.getAdvanceDays();
            if (advanceDays > 0) {
                LocalDate earliest = today.plusDays(advanceDays);
                if (playDate == null) {
                    throw new WdsBusinessException("第" + rowNo + "位游客的游玩日期不能为空");
                }
                if (playDate.isBefore(earliest)) {
                    throw new WdsBusinessException("【" + ticketType.getTypeName() + "】需提前" + advanceDays
                            + "天预订，最早可预订 " + earliest);
                }
            }

            // 实名校验：need_realname=1 时必须填写姓名与 18 位合法身份证号
            String visitorName = trimToNull(req.getVisitorName());
            String visitorIdCard = trimToNull(req.getVisitorIdCard());
            if (visitorIdCard != null) {
                visitorIdCard = visitorIdCard.toUpperCase(Locale.ROOT);
            }
            if (WdsConstants.YES.equals(ticketType.getNeedRealname())) {
                if (visitorName == null) {
                    throw new WdsBusinessException("第" + rowNo + "位游客（" + ticketType.getTypeName() + "）姓名不能为空");
                }
                if (visitorName.length() < WdsConstants.NAME_MIN_LENGTH || visitorName.length() > WdsConstants.NAME_MAX_LENGTH) {
                    throw new WdsBusinessException("第" + rowNo + "位游客姓名长度应为" + WdsConstants.NAME_MIN_LENGTH + "-" + WdsConstants.NAME_MAX_LENGTH + "个字符");
                }
                if (visitorIdCard == null) {
                    throw new WdsBusinessException("第" + rowNo + "位游客（" + ticketType.getTypeName() + "）证件号不能为空");
                }
                if (!ID_CARD_PATTERN.matcher(visitorIdCard).matches()) {
                    throw new WdsBusinessException("第" + rowNo + "位游客身份证号格式不正确，请输入18位身份证号（末位可为X）");
                }
            } else if (visitorName == null) {
                visitorName = "游客";
            }

            // 重复预约校验（填写了证件号即校验）：
            //  1) 同单内不可出现重复身份证号购买同一票种；
            //  2) 同一票种 + 同一游玩日期 + 同一身份证号，已存在有效预约（待支付/已支付/已核销）时拒绝。
            if (visitorIdCard != null) {
                String dedupKey = ticketType.getId() + "|" + visitorIdCard;
                Integer firstRow = seenInOrder.putIfAbsent(dedupKey, rowNo);
                if (firstRow != null) {
                    throw new WdsBusinessException("同一订单内第" + rowNo + "位游客与第" + firstRow
                            + "位游客身份证号重复，同一票种不可重复购买");
                }
                if (includeJinding) {
                    Integer firstJindingRow = seenInOrder.putIfAbsent("JINDING|" + visitorIdCard, rowNo);
                    if (firstJindingRow != null) {
                        throw new WdsBusinessException("同一订单内第" + rowNo + "位游客与第" + firstJindingRow
                                + "位游客身份证号重复，同一游客同日仅可预订一份含金顶套餐");
                    }
                }
                if (playDate != null && orderItemMapper.countActivePurchase(visitorIdCard, ticketType.getId(), playDate) > 0) {
                    throw new WdsBusinessException("第" + rowNo + "位游客 " + visitorName + "（证件号 " + maskIdCard(visitorIdCard)
                            + "）在 " + playDate + " 已预约【" + ticketType.getTypeName()
                            + "】，同一日期同一证件不可重复购买同票种");
                }
                if (includeJinding && playDate != null && orderItemMapper.countActiveJindingPurchase(visitorIdCard, playDate) > 0) {
                    throw new WdsBusinessException("第" + rowNo + "位游客 " + visitorName + "（证件号 " + maskIdCard(visitorIdCard)
                            + "）在 " + playDate + " 已预约含金顶套餐，同一证件同一日期不可重复预约含金顶套餐");
                }
            }

            BigDecimal price = ticketType.getPrice() == null ? BigDecimal.ZERO : ticketType.getPrice();
            prepared.add(new PreparedOrderItem(ticketType, slot, visitorName, visitorIdCard, price));
        }

        // ============ 阶段 2：条件 UPDATE 原子锁定库存 + 构造票明细 ============
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<WdsOrderItem> orderItems = new ArrayList<>(prepared.size());
        for (PreparedOrderItem p : prepared) {
            WdsTicketType ticketType = p.ticketType;
            WdsTicketSlot slot = p.slot;
            // 一张票明细 qty = 1；禁止先 SELECT 判断余量再回写，全部依赖条件 UPDATE 原子扣减。
            // GLOBAL 全天通用票：初始化 SQL 已为每个 GLOBAL 票种生成 00:00:00-23:59:59 日库存池，
            // slot 非空，同样走条件 UPDATE 原子锁定；若管理员未配置库存池则 slot 为 null，跳过扣减（slot_id 落 NULL）。
            if (slot != null) {
                int lockedRows = ticketSlotMapper.lockStock(slot.getId(), 1);
                if (lockedRows == 0) {
                    throw new WdsBusinessException("【" + ticketType.getTypeName() + "】" + slot.getBizDate()
                            + (WdsConstants.STOCK_SLOT.equals(ticketType.getStockMode()) ? " " + slot.getStartTime() + "-" + slot.getEndTime() : "")
                            + " 库存不足或已停售，请调整时段或减少人数");
                }
            }
            totalAmount = totalAmount.add(p.price);

            WdsOrderItem item = new WdsOrderItem();
            item.setId(IdWorker.getIdStr());
            item.setOrderId(orderId);
            item.setSlotId(slot == null ? null : slot.getId());
            item.setTicketTypeId(ticketType.getId());
            item.setVisitorName(p.visitorName);
            item.setVisitorIdCard(p.visitorIdCard);
            item.setVerifyCode(WdsBizNoGenerator.nextVerifyCode(now));
            item.setItemStatus(WdsConstants.ITEM_UNVERIFIED);
            item.setCreateBy(operator);
            item.setCreateTime(now);
            item.setUpdateBy(operator);
            item.setUpdateTime(now);
            item.setDelFlag(0);
            orderItems.add(item);
        }

        // 库存全部锁定成功后，写入订单主表
        WdsOrder order = new WdsOrder();
        order.setId(orderId);
        order.setOrderNo(orderNo);
        order.setContactName(contactName);
        order.setContactPhone(contactPhone);
        order.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        order.setPayAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        order.setOrderStatus(WdsConstants.ORDER_PENDING);
        order.setCreateBy(operator);
        order.setCreateTime(now);
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        order.setDelFlag(0);
        if (baseMapper.insert(order) != 1) {
            throw new WdsBusinessException("订单创建失败，请稍后重试");
        }

        // 批量思路：逐条 insert（主子表数量 <= 20），任何一条失败都会随事务整体回滚
        for (WdsOrderItem item : orderItems) {
            if (orderItemMapper.insert(item) != 1) {
                throw new WdsBusinessException("票明细创建失败，请稍后重试");
            }
        }

        log.info("[B1 下单锁定] orderNo={}, items={}, totalAmount={}, operator={}", orderNo, orderItems.size(), totalAmount, operator);
        return baseMapper.selectOrderDetail(orderId);
    }

    /** 下单校验阶段暂存的单张票信息 */
    private static final class PreparedOrderItem {
        private final WdsTicketType ticketType;
        private final WdsTicketSlot slot;
        private final String visitorName;
        private final String visitorIdCard;
        private final BigDecimal price;

        private PreparedOrderItem(WdsTicketType ticketType, WdsTicketSlot slot, String visitorName, String visitorIdCard, BigDecimal price) {
            this.ticketType = ticketType;
            this.slot = slot;
            this.visitorName = visitorName;
            this.visitorIdCard = visitorIdCard;
            this.price = price;
        }
    }

    private static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() <= 8) {
            return idCard == null ? "" : idCard;
        }
        return idCard.substring(0, 3) + "********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * B2 支付（锁定转售出）。
     * 先锁定订单行并做状态 CAS（0 -> 1），再对每条票明细执行：
     * UPDATE wds_ticket_slot SET locked = locked - 1, sold = sold + 1 WHERE id = slotId
     * 任一步骤失败，订单状态与库存变更整体回滚。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WdsOrderVO pay(String id) {
        if (!StringUtils.hasText(id)) {
            throw new WdsBusinessException("订单ID不能为空");
        }
        final String operator = WdsOperatorUtil.currentUsername();
        WdsOrder order = baseMapper.selectByIdForUpdate(id);
        if (order == null) {
            throw new WdsBusinessException("订单不存在或已删除");
        }
        if (!WdsConstants.ORDER_PENDING.equals(order.getOrderStatus())) {
            throw new WdsBusinessException("订单当前为【" + orderStatusText(order.getOrderStatus()) + "】，不能支付");
        }

        int updated = baseMapper.markPaid(id, LocalDateTime.now(), operator);
        if (updated != 1) {
            throw new WdsBusinessException("订单状态已变化，请刷新后重试");
        }

        List<WdsOrderItem> items = orderItemMapper.selectPlainByOrderId(id);
        if (items.isEmpty()) {
            throw new WdsBusinessException("订单没有票明细，无法支付");
        }
        for (int i = 0; i < items.size(); i++) {
            WdsOrderItem item = items.get(i);
            if (!StringUtils.hasText(item.getSlotId())) {
                // GLOBAL 全天通用票不绑库存批次，无锁定量需要转售出
                continue;
            }
            // B2 锁定转售出（条件 UPDATE，防负库存）
            int soldRows = ticketSlotMapper.confirmSale(item.getSlotId(), 1);
            if (soldRows != 1) {
                throw new WdsBusinessException("第" + (i + 1) + "张票库存确认失败，支付已回滚，请稍后重试");
            }
        }

        log.info("[B2 支付确认] orderNo={}, items={}, operator={}", order.getOrderNo(), items.size(), operator);
        return baseMapper.selectOrderDetail(id);
    }

    /**
     * 取消待支付订单：订单 0 -> 4，并逐条释放锁定库存。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WdsOrderVO cancelOrder(String id) {
        if (!StringUtils.hasText(id)) {
            throw new WdsBusinessException("订单ID不能为空");
        }
        final String operator = WdsOperatorUtil.currentUsername();
        WdsOrder order = baseMapper.selectByIdForUpdate(id);
        if (order == null) {
            throw new WdsBusinessException("订单不存在或已删除");
        }
        if (!WdsConstants.ORDER_PENDING.equals(order.getOrderStatus())) {
            throw new WdsBusinessException("仅待支付订单可以取消，当前状态为【" + orderStatusText(order.getOrderStatus()) + "】");
        }
        int updated = baseMapper.markCancelled(id, operator);
        if (updated != 1) {
            throw new WdsBusinessException("订单状态已变化，请刷新后重试");
        }
        List<WdsOrderItem> items = orderItemMapper.selectPlainByOrderId(id);
        for (int i = 0; i < items.size(); i++) {
            WdsOrderItem item = items.get(i);
            if (!StringUtils.hasText(item.getSlotId())) {
                continue;
            }
            int released = ticketSlotMapper.releaseLock(item.getSlotId(), 1);
            if (released != 1) {
                throw new WdsBusinessException("第" + (i + 1) + "张票锁定库存释放失败，取消操作已回滚");
            }
        }
        log.info("[取消订单] orderNo={}, releasedItems={}, operator={}", order.getOrderNo(), items.size(), operator);
        return baseMapper.selectOrderDetail(id);
    }

    /**
     * 仅允许删除已取消/已退票订单，订单与票明细一并逻辑删除，已核销订单不可删除。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(String id) {
        if (!StringUtils.hasText(id)) {
            throw new WdsBusinessException("订单ID不能为空");
        }
        WdsOrder order = baseMapper.selectById(id);
        if (order == null) {
            throw new WdsBusinessException("订单不存在或已删除");
        }
        if (!WdsConstants.ORDER_CANCELLED.equals(order.getOrderStatus())
                && !WdsConstants.ORDER_REFUNDED.equals(order.getOrderStatus())) {
            throw new WdsBusinessException("仅已取消或已退票的订单可以删除");
        }
        List<WdsOrderItem> items = orderItemMapper.selectPlainByOrderId(id);
        for (WdsOrderItem item : items) {
            orderItemMapper.deleteById(item.getId());
        }
        baseMapper.deleteById(id);
    }

    /**
     * 解析并校验库存批次。
     * SLOT：slotId 必填，必须属于该票种、启用、日期不早于今天；
     * GLOBAL：不要求游客选时段，按 bizDate 查询 00:00:00-23:59:59 的全天库存池。
     */
    private WdsTicketSlot resolveSlot(WdsTicketType ticketType, WdsOrderItemDTO req, LocalDate today, int rowNo,
                                      boolean needSlot) {
        if (!needSlot) {
            LocalDate bizDate = req.getBizDate();
            if (bizDate == null && StringUtils.hasText(req.getSlotId())) {
                WdsTicketSlot given = ticketSlotMapper.selectById(req.getSlotId());
                if (given != null) {
                    bizDate = given.getBizDate();
                }
            }
            if (bizDate == null) {
                throw new WdsBusinessException("第" + rowNo + "位游客的游玩日期不能为空");
            }
            if (bizDate.isBefore(today)) {
                throw new WdsBusinessException("第" + rowNo + "位游客的游玩日期不能早于今天");
            }
            WdsTicketSlot pool = ticketSlotMapper.selectGlobalPool(ticketType.getId(), bizDate);
            // 初始化 SQL 为每个 GLOBAL 票种生成 00:00:00-23:59:59 的按日库存池：
            //   - 库存池存在但状态为停用 → 拒绝下单；
            //   - 库存池存在且启用 → 返回该批次，后续走条件 UPDATE 原子锁定（库存不足 / 售罄由 lockStock 兜底）；
            //   - 管理员未配置库存池 → 返回 null，表示该票种不绑定库存批次、不做库存扣减（slot_id 落 NULL）。
            if (pool != null && !WdsConstants.YES.equals(pool.getStatus())) {
                throw new WdsBusinessException("【" + ticketType.getTypeName() + "】" + bizDate + " 当日库存已关闭，请选择其他日期");
            }
            return pool;
        }

        // SLOT / 含金顶分时套餐：必须传 slot_id
        if (!StringUtils.hasText(req.getSlotId())) {
            throw new WdsBusinessException("【" + ticketType.getTypeName() + "】为分时预约套餐，请选择入园时段");
        }
        WdsTicketSlot slot = ticketSlotMapper.selectById(req.getSlotId());
        if (slot == null) {
            throw new WdsBusinessException("所选入园时段不存在或已下架");
        }
        if (!ticketType.getId().equals(slot.getTicketTypeId())) {
            throw new WdsBusinessException("所选入园时段与票种不匹配");
        }
        if (!WdsConstants.YES.equals(slot.getStatus())) {
            throw new WdsBusinessException("所选入园时段已停售，请选择其他时段");
        }
        if (slot.getBizDate() == null || slot.getBizDate().isBefore(today)) {
            throw new WdsBusinessException("所选入园时段已过期，请选择今天及以后的时段");
        }
        if (req.getBizDate() != null && !req.getBizDate().equals(slot.getBizDate())) {
            throw new WdsBusinessException("游玩日期与所选时段不一致，请重新选择");
        }
        return slot;
    }

    private String orderStatusText(String status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case WdsConstants.ORDER_PENDING -> "待支付";
            case WdsConstants.ORDER_PAID -> "已支付";
            case WdsConstants.ORDER_VERIFIED -> "已核销";
            case WdsConstants.ORDER_REFUNDED -> "已退票";
            case WdsConstants.ORDER_CANCELLED -> "已取消";
            default -> "未知";
        };
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
