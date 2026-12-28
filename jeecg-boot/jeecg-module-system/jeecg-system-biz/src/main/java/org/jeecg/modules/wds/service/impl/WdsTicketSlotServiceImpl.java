package org.jeecg.modules.wds.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.wds.constant.WdsConstants;
import org.jeecg.modules.wds.dto.WdsTicketSlotQuery;
import org.jeecg.modules.wds.entity.WdsTicketSlot;
import org.jeecg.modules.wds.entity.WdsTicketType;
import org.jeecg.modules.wds.exception.WdsBusinessException;
import org.jeecg.modules.wds.mapper.WdsTicketSlotMapper;
import org.jeecg.modules.wds.mapper.WdsTicketTypeMapper;
import org.jeecg.modules.wds.service.IWdsTicketSlotService;
import org.jeecg.modules.wds.util.WdsOperatorUtil;
import org.jeecg.modules.wds.vo.WdsTicketSlotVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class WdsTicketSlotServiceImpl extends ServiceImpl<WdsTicketSlotMapper, WdsTicketSlot> implements IWdsTicketSlotService {

    @Autowired
    private WdsTicketTypeMapper ticketTypeMapper;

    @Override
    public IPage<WdsTicketSlotVO> queryPage(Page<WdsTicketSlotVO> page, WdsTicketSlotQuery query) {
        return baseMapper.selectSlotPage(page, query);
    }

    @Override
    public List<WdsTicketSlotVO> listAvailable(String ticketTypeId, LocalDate bizDate) {
        return listAvailable(ticketTypeId, bizDate, false);
    }

    @Override
    public List<WdsTicketSlotVO> listAvailable(String ticketTypeId, LocalDate bizDate, boolean includeAll) {
        if (!StringUtils.hasText(ticketTypeId) || bizDate == null) {
            throw new WdsBusinessException("票种和游玩日期不能为空");
        }
        return baseMapper.selectAvailableSlots(ticketTypeId, bizDate, includeAll);
    }

    @Override
    public WdsTicketSlotVO getSlotDetail(String id) {
        if (!StringUtils.hasText(id)) {
            return null;
        }
        return baseMapper.selectSlotDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSlot(WdsTicketSlot slot) {
        WdsTicketType ticketType = requireTicketType(slot.getTicketTypeId());
        if (!WdsConstants.YES.equals(ticketType.getStatus())) {
            throw new WdsBusinessException("票种已停用，不能新增库存批次");
        }
        if (slot.getBizDate() == null) {
            throw new WdsBusinessException("游玩日期不能为空");
        }
        if (slot.getBizDate().isBefore(LocalDate.now())) {
            throw new WdsBusinessException("库存日期不能早于今天");
        }
        normalizeTimes(slot, ticketType);
        if (slot.getCapacity() == null || slot.getCapacity() <= 0) {
            throw new WdsBusinessException("库存总量必须大于0");
        }
        Long duplicate = baseMapper.selectCount(new LambdaQueryWrapper<WdsTicketSlot>()
                .eq(WdsTicketSlot::getTicketTypeId, ticketType.getId())
                .eq(WdsTicketSlot::getBizDate, slot.getBizDate())
                .eq(WdsTicketSlot::getStartTime, slot.getStartTime()));
        if (duplicate != null && duplicate > 0) {
            throw new WdsBusinessException("该票种在 " + slot.getBizDate() + " " + slot.getStartTime() + " 已存在库存批次");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = WdsOperatorUtil.currentUsername();
        slot.setId(null);
        slot.setScenicId(ticketType.getScenicId());
        slot.setSold(0);
        slot.setLocked(0);
        if (!StringUtils.hasText(slot.getStatus())) {
            slot.setStatus(WdsConstants.YES);
        }
        slot.setCreateBy(operator);
        slot.setCreateTime(now);
        slot.setUpdateBy(operator);
        slot.setUpdateTime(now);
        slot.setDelFlag(0);
        if (baseMapper.insert(slot) != 1) {
            throw new WdsBusinessException("新增库存批次失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSlot(WdsTicketSlot slot) {
        if (slot == null || !StringUtils.hasText(slot.getId())) {
            throw new WdsBusinessException("库存批次ID不能为空");
        }
        WdsTicketSlot existing = baseMapper.selectById(slot.getId());
        if (existing == null) {
            throw new WdsBusinessException("库存批次不存在或已删除");
        }
        WdsTicketType ticketType = requireTicketType(slot.getTicketTypeId());
        if (slot.getBizDate() == null) {
            throw new WdsBusinessException("游玩日期不能为空");
        }
        normalizeTimes(slot, ticketType);
        int sold = existing.getSold() == null ? 0 : existing.getSold();
        int locked = existing.getLocked() == null ? 0 : existing.getLocked();
        boolean scopeChanged = !existing.getTicketTypeId().equals(ticketType.getId())
                || !existing.getBizDate().equals(slot.getBizDate())
                || !existing.getStartTime().equals(slot.getStartTime())
                || !existing.getEndTime().equals(slot.getEndTime());
        if (scopeChanged && sold + locked > 0) {
            throw new WdsBusinessException("该批次已有售票或锁定库存，不能修改票种、日期或时段，仅可调整总量与状态");
        }
        if (slot.getCapacity() == null || slot.getCapacity() < sold + locked) {
            throw new WdsBusinessException("库存总量不能小于已售数量与已锁定数量之和（" + (sold + locked) + "）");
        }
        Long duplicate = baseMapper.selectCount(new LambdaQueryWrapper<WdsTicketSlot>()
                .eq(WdsTicketSlot::getTicketTypeId, ticketType.getId())
                .eq(WdsTicketSlot::getBizDate, slot.getBizDate())
                .eq(WdsTicketSlot::getStartTime, slot.getStartTime())
                .ne(WdsTicketSlot::getId, existing.getId()));
        if (duplicate != null && duplicate > 0) {
            throw new WdsBusinessException("该票种在 " + slot.getBizDate() + " " + slot.getStartTime() + " 已存在库存批次");
        }
        existing.setScenicId(ticketType.getScenicId());
        existing.setTicketTypeId(ticketType.getId());
        existing.setBizDate(slot.getBizDate());
        existing.setStartTime(slot.getStartTime());
        existing.setEndTime(slot.getEndTime());
        existing.setCapacity(slot.getCapacity());
        existing.setStatus(StringUtils.hasText(slot.getStatus()) ? slot.getStatus() : existing.getStatus());
        // sold / locked 只能由库存业务 SQL 修改，这里绝不接受前端传值
        existing.setUpdateBy(WdsOperatorUtil.currentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        if (baseMapper.updateById(existing) != 1) {
            throw new WdsBusinessException("修改库存批次失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSlot(String id) {
        if (!StringUtils.hasText(id)) {
            throw new WdsBusinessException("库存批次ID不能为空");
        }
        WdsTicketSlot existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new WdsBusinessException("库存批次不存在或已删除");
        }
        int sold = existing.getSold() == null ? 0 : existing.getSold();
        int locked = existing.getLocked() == null ? 0 : existing.getLocked();
        if (sold > 0 || locked > 0) {
            throw new WdsBusinessException("该批次已有售票或锁定库存，不能删除，可将状态改为停售");
        }
        baseMapper.deleteById(id);
    }

    private WdsTicketType requireTicketType(String ticketTypeId) {
        if (!StringUtils.hasText(ticketTypeId)) {
            throw new WdsBusinessException("票种不能为空");
        }
        WdsTicketType ticketType = ticketTypeMapper.selectById(ticketTypeId);
        if (ticketType == null) {
            throw new WdsBusinessException("票种不存在或已删除");
        }
        return ticketType;
    }

    /**
     * GLOBAL 票种强制使用全天库存池（00:00:00 - 23:59:59），不绑定具体时段；
     * SLOT 票种必须传入合法的起止时间。
     */
    private void normalizeTimes(WdsTicketSlot slot, WdsTicketType ticketType) {
        boolean needSlot = WdsConstants.STOCK_SLOT.equals(ticketType.getStockMode())
                || WdsConstants.YES.equals(ticketType.getIncludeJinding());
        if (!needSlot) {
            slot.setStartTime(WdsConstants.GLOBAL_POOL_START);
            slot.setEndTime(WdsConstants.GLOBAL_POOL_END);
            return;
        }
        LocalTime start = slot.getStartTime();
        LocalTime end = slot.getEndTime();
        if (start == null || end == null) {
            throw new WdsBusinessException("分时票种必须填写时段开始时间和结束时间");
        }
        if (!end.isAfter(start)) {
            throw new WdsBusinessException("时段结束时间必须晚于开始时间");
        }
        slot.setStartTime(start.withNano(0));
        slot.setEndTime(end.withNano(0));
    }
}
