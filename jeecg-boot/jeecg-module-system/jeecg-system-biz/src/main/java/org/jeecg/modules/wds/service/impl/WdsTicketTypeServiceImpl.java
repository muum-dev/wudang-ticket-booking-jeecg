package org.jeecg.modules.wds.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.wds.constant.WdsConstants;
import org.jeecg.modules.wds.dto.WdsTicketTypeQuery;
import org.jeecg.modules.wds.entity.WdsScenic;
import org.jeecg.modules.wds.entity.WdsTicketSlot;
import org.jeecg.modules.wds.entity.WdsTicketType;
import org.jeecg.modules.wds.exception.WdsBusinessException;
import org.jeecg.modules.wds.mapper.WdsScenicMapper;
import org.jeecg.modules.wds.mapper.WdsTicketSlotMapper;
import org.jeecg.modules.wds.mapper.WdsTicketTypeMapper;
import org.jeecg.modules.wds.service.IWdsTicketTypeService;
import org.jeecg.modules.wds.util.WdsOperatorUtil;
import org.jeecg.modules.wds.vo.WdsTicketTypeGroupVO;
import org.jeecg.modules.wds.vo.WdsTicketTypeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WdsTicketTypeServiceImpl extends ServiceImpl<WdsTicketTypeMapper, WdsTicketType> implements IWdsTicketTypeService {

    @Autowired
    private WdsScenicMapper scenicMapper;

    @Autowired
    private WdsTicketSlotMapper ticketSlotMapper;

    @Override
    public IPage<WdsTicketTypeVO> queryPage(Page<WdsTicketTypeVO> page, WdsTicketTypeQuery query) {
        return baseMapper.selectTypePage(page, query);
    }

    @Override
    public List<WdsTicketTypeVO> listEnabled(String scenicId) {
        // Mapper 内按 scenicId 查询时同时带出 GLOBAL 全场通用票（tt.scenic_id = scenicId OR stock_mode = 'GLOBAL'）
        return baseMapper.selectEnabledTypes(scenicId);
    }

    @Override
    public List<WdsTicketTypeGroupVO> listGrouped(String scenicId) {
        List<WdsTicketTypeVO> all = baseMapper.selectEnabledTypes(scenicId);
        Map<String, WdsTicketTypeGroupVO> grouped = new LinkedHashMap<>();
        for (WdsTicketTypeVO type : all) {
            String category = StringUtils.hasText(type.getCategoryName()) ? type.getCategoryName() : "其他";
            WdsTicketTypeGroupVO group = grouped.computeIfAbsent(category, WdsTicketTypeGroupVO::new);
            group.getTypes().add(type);
        }
        List<WdsTicketTypeGroupVO> result = new ArrayList<>(grouped.values());
        for (WdsTicketTypeGroupVO group : result) {
            group.setCount(group.getTypes().size());
        }
        return result;
    }

    @Override
    public WdsTicketTypeVO getTypeDetail(String id) {
        if (!StringUtils.hasText(id)) {
            return null;
        }
        return baseMapper.selectTypeDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveType(WdsTicketType type) {
        normalize(type);
        WdsScenic scenic = scenicMapper.selectById(type.getScenicId());
        if (scenic == null || !WdsConstants.YES.equals(scenic.getStatus())) {
            throw new WdsBusinessException("所属景点不存在或已停用");
        }
        Long sameCode = baseMapper.selectCount(new LambdaQueryWrapper<WdsTicketType>()
                .eq(WdsTicketType::getTypeCode, type.getTypeCode()));
        if (sameCode != null && sameCode > 0) {
            throw new WdsBusinessException("票种编码【" + type.getTypeCode() + "】已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = WdsOperatorUtil.currentUsername();
        type.setId(null);
        type.setPrice(type.getPrice().setScale(2, RoundingMode.HALF_UP));
        if (!StringUtils.hasText(type.getNeedRealname())) {
            type.setNeedRealname(WdsConstants.YES);
        }
        if (!StringUtils.hasText(type.getStatus())) {
            type.setStatus(WdsConstants.YES);
        }
        if (!StringUtils.hasText(type.getCategoryName())) {
            type.setCategoryName("其他");
        }
        if (type.getAdvanceDays() == null) {
            type.setAdvanceDays(0);
        }
        if (!StringUtils.hasText(type.getIncludeJinding())) {
            // 默认与库存模式保持一致：分时套餐视为含金顶分时，通用套餐视为不含金顶
            type.setIncludeJinding(WdsConstants.STOCK_SLOT.equals(type.getStockMode()) ? WdsConstants.YES : WdsConstants.NO);
        }
        type.setFeeDesc(trimToNull(type.getFeeDesc()));
        type.setCreateBy(operator);
        type.setCreateTime(now);
        type.setUpdateBy(operator);
        type.setUpdateTime(now);
        type.setDelFlag(0);
        if (baseMapper.insert(type) != 1) {
            throw new WdsBusinessException("新增票种失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateType(WdsTicketType type) {
        if (type == null || !StringUtils.hasText(type.getId())) {
            throw new WdsBusinessException("票种ID不能为空");
        }
        WdsTicketType existing = baseMapper.selectById(type.getId());
        if (existing == null) {
            throw new WdsBusinessException("票种不存在或已删除");
        }
        normalize(type);
        WdsScenic scenic = scenicMapper.selectById(type.getScenicId());
        if (scenic == null || !WdsConstants.YES.equals(scenic.getStatus())) {
            throw new WdsBusinessException("所属景点不存在或已停用");
        }
        Long sameCode = baseMapper.selectCount(new LambdaQueryWrapper<WdsTicketType>()
                .eq(WdsTicketType::getTypeCode, type.getTypeCode())
                .ne(WdsTicketType::getId, type.getId()));
        if (sameCode != null && sameCode > 0) {
            throw new WdsBusinessException("票种编码【" + type.getTypeCode() + "】已存在");
        }
        Long slotCount = ticketSlotMapper.selectCount(new LambdaQueryWrapper<WdsTicketSlot>()
                .eq(WdsTicketSlot::getTicketTypeId, type.getId()));
        boolean scopeChanged = !existing.getScenicId().equals(type.getScenicId())
                || !existing.getStockMode().equals(type.getStockMode());
        if (scopeChanged && slotCount != null && slotCount > 0) {
            throw new WdsBusinessException("该票种已生成库存批次，不能修改所属景点或库存模式");
        }
        existing.setScenicId(type.getScenicId());
        existing.setTypeName(type.getTypeName());
        existing.setTypeCode(type.getTypeCode());
        existing.setPrice(type.getPrice().setScale(2, RoundingMode.HALF_UP));
        existing.setNeedRealname(StringUtils.hasText(type.getNeedRealname()) ? type.getNeedRealname() : existing.getNeedRealname());
        existing.setStockMode(type.getStockMode());
        existing.setCategoryName(StringUtils.hasText(type.getCategoryName()) ? type.getCategoryName().trim() : "其他");
        existing.setTicketDesc(type.getTicketDesc() == null ? null : type.getTicketDesc().trim());
        existing.setAdvanceDays(type.getAdvanceDays() == null ? 0 : type.getAdvanceDays());
        existing.setIncludeJinding(StringUtils.hasText(type.getIncludeJinding())
                ? type.getIncludeJinding()
                : (WdsConstants.STOCK_SLOT.equals(type.getStockMode()) ? WdsConstants.YES : WdsConstants.NO));
        existing.setFeeDesc(trimToNull(type.getFeeDesc()));
        existing.setStatus(type.getStatus());
        existing.setUpdateBy(WdsOperatorUtil.currentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        if (baseMapper.updateById(existing) != 1) {
            throw new WdsBusinessException("修改票种失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteType(String id) {
        if (!StringUtils.hasText(id)) {
            throw new WdsBusinessException("票种ID不能为空");
        }
        WdsTicketType existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new WdsBusinessException("票种不存在或已删除");
        }
        Long slotCount = ticketSlotMapper.selectCount(new LambdaQueryWrapper<WdsTicketSlot>()
                .eq(WdsTicketSlot::getTicketTypeId, id));
        if (slotCount != null && slotCount > 0) {
            throw new WdsBusinessException("该票种下存在库存批次，请先删除库存批次后再删除票种");
        }
        baseMapper.deleteById(id);
    }

    private void normalize(WdsTicketType type) {
        type.setScenicId(trim(type.getScenicId()));
        type.setTypeName(trim(type.getTypeName()));
        type.setTypeCode(trim(type.getTypeCode()).toUpperCase());
        if (StringUtils.hasText(type.getStockMode())) {
            type.setStockMode(type.getStockMode().trim().toUpperCase());
        }
        type.setCategoryName(trim(type.getCategoryName()));
        type.setTicketDesc(type.getTicketDesc() == null ? null : type.getTicketDesc().trim());
        type.setFeeDesc(trimToNull(type.getFeeDesc()));
        if (type.getAdvanceDays() == null) {
            type.setAdvanceDays(0);
        }
        if (StringUtils.hasText(type.getIncludeJinding())) {
            type.setIncludeJinding(type.getIncludeJinding().trim());
        } else {
            type.setIncludeJinding(WdsConstants.STOCK_SLOT.equals(type.getStockMode()) ? WdsConstants.YES : WdsConstants.NO);
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
