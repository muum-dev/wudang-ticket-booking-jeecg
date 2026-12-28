package org.jeecg.modules.wds.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.wds.constant.WdsConstants;
import org.jeecg.modules.wds.dto.WdsOrderItemQuery;
import org.jeecg.modules.wds.dto.WdsVerifyDTO;
import org.jeecg.modules.wds.entity.WdsOrder;
import org.jeecg.modules.wds.entity.WdsOrderItem;
import org.jeecg.modules.wds.entity.WdsVerifyRecord;
import org.jeecg.modules.wds.exception.WdsBusinessException;
import org.jeecg.modules.wds.mapper.WdsOrderItemMapper;
import org.jeecg.modules.wds.mapper.WdsOrderMapper;
import org.jeecg.modules.wds.mapper.WdsTicketSlotMapper;
import org.jeecg.modules.wds.mapper.WdsVerifyRecordMapper;
import org.jeecg.modules.wds.service.IWdsOrderItemService;
import org.jeecg.modules.wds.util.WdsOperatorUtil;
import org.jeecg.modules.wds.vo.WdsOrderItemVO;
import org.jeecg.modules.wds.vo.WdsOrderVO;
import org.jeecg.modules.wds.vo.WdsVerifyRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * 票明细服务：B3 核销、B4 退票回补库存。
 */
@Slf4j
@Service
public class WdsOrderItemServiceImpl extends ServiceImpl<WdsOrderItemMapper, WdsOrderItem> implements IWdsOrderItemService {

    @Autowired
    private WdsOrderMapper orderMapper;

    @Autowired
    private WdsTicketSlotMapper ticketSlotMapper;

    @Autowired
    private WdsVerifyRecordMapper verifyRecordMapper;

    @Override
    public IPage<WdsOrderItemVO> queryItemPage(Page<WdsOrderItemVO> page, WdsOrderItemQuery query) {
        return baseMapper.selectItemPage(page, query);
    }

    @Override
    public WdsOrderItemVO getItemDetail(String id) {
        if (!StringUtils.hasText(id)) {
            return null;
        }
        return baseMapper.selectItemDetail(id);
    }

    /**
     * B3 核销。
     * 1) 按 verify_code 查票明细；
     * 2) 锁定订单行，串行化同一订单的核销/退票，校验票明细为未核销且订单已支付；
     * 3) 条件 UPDATE 票明细 item_status 0 -> 1（影响行数必须为 1）；
     * 4) 插入 wds_verify_record，由唯一键 uk_verify_item 兜底防重复核销；
     * 5) 若订单下所有票均已核销，订单状态 1 -> 2。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WdsVerifyRecordVO verify(WdsVerifyDTO dto) {
        if (dto == null || !StringUtils.hasText(dto.getVerifyCode())) {
            throw new WdsBusinessException("核销码不能为空");
        }
        final String verifyCode = dto.getVerifyCode().trim().toUpperCase(Locale.ROOT);
        final String channel = normalizeChannel(dto.getChannel());
        final String operator = WdsOperatorUtil.currentUsername();

        WdsOrderItem snapshot = baseMapper.selectByVerifyCode(verifyCode);
        if (snapshot == null) {
            throw new WdsBusinessException("核销码无效，未找到对应门票");
        }

        // 锁定父订单，和该订单的退票、其他票核销互斥
        WdsOrder order = orderMapper.selectByIdForUpdate(snapshot.getOrderId());
        if (order == null) {
            throw new WdsBusinessException("门票所属订单不存在或已删除");
        }
        // 拿到订单锁后重新读取票明细，确保看到最新状态
        WdsOrderItem item = baseMapper.selectById(snapshot.getId());
        if (item == null) {
            throw new WdsBusinessException("票明细不存在或已删除");
        }
        if (WdsConstants.ITEM_VERIFIED.equals(item.getItemStatus())) {
            throw new WdsBusinessException("该票已核销，请勿重复核销");
        }
        if (WdsConstants.ITEM_REFUNDED.equals(item.getItemStatus())) {
            throw new WdsBusinessException("该票已退票，不可核销");
        }
        if (!WdsConstants.ITEM_UNVERIFIED.equals(item.getItemStatus())) {
            throw new WdsBusinessException("票状态异常，无法核销");
        }
        if (!WdsConstants.ORDER_PAID.equals(order.getOrderStatus())) {
            throw new WdsBusinessException(orderNotPaidMessage(order.getOrderStatus()));
        }

        final LocalDateTime now = LocalDateTime.now();
        // B3 条件 UPDATE：只有 item_status='0' 才能更新成功
        int updated = baseMapper.verifyItem(item.getId(), now, operator);
        if (updated != 1) {
            throw new WdsBusinessException("核销失败：票状态已变更，请刷新后重试");
        }

        WdsVerifyRecord record = new WdsVerifyRecord();
        record.setId(IdWorker.getIdStr());
        record.setOrderItemId(item.getId());
        record.setVerifyBy(operator);
        record.setVerifyTime(now);
        record.setVerifyChannel(channel);
        record.setCreateBy(operator);
        record.setCreateTime(now);
        try {
            // 唯一键 uk_verify_item(order_item_id) 兜底：并发场景下第二次插入会失败并整体回滚
            verifyRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            log.warn("[B3 核销] 唯一键拦截重复核销, verifyCode={}", verifyCode);
            throw new WdsBusinessException("该票已核销，请勿重复核销", e);
        }

        int unverified = baseMapper.countUnverifiedByOrderId(order.getId());
        if (unverified == 0) {
            int orderUpdated = orderMapper.markVerified(order.getId(), operator);
            if (orderUpdated != 1) {
                throw new WdsBusinessException("订单状态更新失败，核销已回滚，请稍后重试");
            }
        }

        log.info("[B3 核销] verifyCode={}, orderNo={}, channel={}, operator={}, orderFinished={}",
                verifyCode, order.getOrderNo(), channel, operator, unverified == 0);
        WdsVerifyRecordVO result = verifyRecordMapper.selectRecordDetail(record.getId());
        if (result == null) {
            throw new WdsBusinessException("核销记录生成失败，核销已回滚");
        }
        return result;
    }

    /**
     * B4 退票（整单退票，回补库存）。
     * 同一订单只有全部票明细均未核销时才允许退票，避免“部分核销后又整单退款”的账实不一致；
     * 因此只需传订单下任意一张票明细ID，即可退整单。
     * 步骤：校验未核销 -> UPDATE wds_ticket_slot SET sold = sold - qty（条件更新） ->
     *      更新每张 wds_order_item.item_status='2' -> 更新 wds_order.order_status='3'。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WdsOrderVO refund(String itemId) {
        if (!StringUtils.hasText(itemId)) {
            throw new WdsBusinessException("票明细ID不能为空");
        }
        final String operator = WdsOperatorUtil.currentUsername();
        WdsOrderItem target = baseMapper.selectById(itemId);
        if (target == null) {
            throw new WdsBusinessException("票明细不存在或已删除");
        }
        // 锁定父订单，和核销、其他退票请求互斥
        WdsOrder order = orderMapper.selectByIdForUpdate(target.getOrderId());
        if (order == null) {
            throw new WdsBusinessException("订单不存在或已删除");
        }
        if (WdsConstants.ORDER_REFUNDED.equals(order.getOrderStatus())) {
            throw new WdsBusinessException("订单已退票，请勿重复申请");
        }
        if (!WdsConstants.ORDER_PAID.equals(order.getOrderStatus())) {
            throw new WdsBusinessException("仅已支付且未核销的订单支持退票，当前订单状态为【"
                    + orderStatusText(order.getOrderStatus()) + "】");
        }

        List<WdsOrderItem> items = baseMapper.selectPlainByOrderId(order.getId());
        if (items.isEmpty()) {
            throw new WdsBusinessException("订单没有票明细，无法退票");
        }
        // 校验整单全部票明细均未核销（包括目标票）
        for (int i = 0; i < items.size(); i++) {
            WdsOrderItem item = items.get(i);
            if (WdsConstants.ITEM_VERIFIED.equals(item.getItemStatus())) {
                throw new WdsBusinessException("订单内第" + (i + 1) + "张票已核销，不支持退票");
            }
            if (WdsConstants.ITEM_REFUNDED.equals(item.getItemStatus())) {
                throw new WdsBusinessException("订单内第" + (i + 1) + "张票已退票，请勿重复申请");
            }
            if (!WdsConstants.ITEM_UNVERIFIED.equals(item.getItemStatus())) {
                throw new WdsBusinessException("订单内第" + (i + 1) + "张票状态异常，无法退票");
            }
        }

        // 逐张回补库存并更新票明细；任何一张失败则整体回滚
        for (int i = 0; i < items.size(); i++) {
            WdsOrderItem item = items.get(i);
            if (StringUtils.hasText(item.getSlotId())) {
                // B4 回补库存：sold = sold - qty（qty=1），条件 sold >= 1 防负库存
                int restored = ticketSlotMapper.restoreSold(item.getSlotId(), 1);
                if (restored != 1) {
                    throw new WdsBusinessException("第" + (i + 1) + "张票库存回补失败，退票已回滚，请稍后重试");
                }
            }
            // GLOBAL 全天通用票未占用 wds_ticket_slot（slot_id 为 NULL），无需回补库存，只更新票明细状态
            // 仅未核销票可置为已退票
            int refundedItem = baseMapper.refundItem(item.getId(), operator);
            if (refundedItem != 1) {
                throw new WdsBusinessException("第" + (i + 1) + "张票状态已变化，退票已回滚，请刷新后重试");
            }
        }

        int orderUpdated = orderMapper.markRefunded(order.getId(), operator);
        if (orderUpdated != 1) {
            throw new WdsBusinessException("订单状态更新失败，退票已回滚，请稍后重试");
        }
        log.info("[B4 退票回补] orderNo={}, refundedItems={}, operator={}", order.getOrderNo(), items.size(), operator);
        return orderMapper.selectOrderDetail(order.getId());
    }

    private String normalizeChannel(String channel) {
        if (!StringUtils.hasText(channel)) {
            return WdsConstants.CHANNEL_BACKEND;
        }
        String normalized = channel.trim().toUpperCase(Locale.ROOT);
        if (!WdsConstants.VERIFY_CHANNELS.contains(normalized)) {
            throw new WdsBusinessException("核销渠道不合法，仅支持 GATE / HANDHELD / BACKEND");
        }
        return normalized;
    }

    private String orderNotPaidMessage(String orderStatus) {
        if (WdsConstants.ORDER_PENDING.equals(orderStatus)) {
            return "订单尚未支付，不能核销";
        }
        if (WdsConstants.ORDER_REFUNDED.equals(orderStatus)) {
            return "订单已退票，不能核销";
        }
        if (WdsConstants.ORDER_CANCELLED.equals(orderStatus)) {
            return "订单已取消，不能核销";
        }
        if (WdsConstants.ORDER_VERIFIED.equals(orderStatus)) {
            return "订单已全部核销，不能重复核销";
        }
        return "订单状态异常，不能核销";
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
}
