package org.jeecg.modules.wds.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.wds.dto.WdsScenicQuery;
import org.jeecg.modules.wds.entity.WdsScenic;
import org.jeecg.modules.wds.entity.WdsTicketType;
import org.jeecg.modules.wds.exception.WdsBusinessException;
import org.jeecg.modules.wds.mapper.WdsScenicMapper;
import org.jeecg.modules.wds.mapper.WdsTicketTypeMapper;
import org.jeecg.modules.wds.service.IWdsScenicService;
import org.jeecg.modules.wds.util.WdsOperatorUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WdsScenicServiceImpl extends ServiceImpl<WdsScenicMapper, WdsScenic> implements IWdsScenicService {

    @Autowired
    private WdsTicketTypeMapper ticketTypeMapper;

    @Override
    public IPage<WdsScenic> queryPage(Page<WdsScenic> page, WdsScenicQuery query) {
        LambdaQueryWrapper<WdsScenic> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.hasText(query.getScenicName()), WdsScenic::getScenicName, query.getScenicName())
                    .like(StringUtils.hasText(query.getScenicCode()), WdsScenic::getScenicCode, query.getScenicCode())
                    .eq(StringUtils.hasText(query.getStatus()), WdsScenic::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(WdsScenic::getCreateTime).orderByDesc(WdsScenic::getId);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<WdsScenic> listEnabled() {
        return baseMapper.selectEnabledList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveScenic(WdsScenic scenic) {
        normalize(scenic);
        validateTime(scenic);
        Long sameCode = baseMapper.selectCount(new LambdaQueryWrapper<WdsScenic>()
                .eq(WdsScenic::getScenicCode, scenic.getScenicCode()));
        if (sameCode != null && sameCode > 0) {
            throw new WdsBusinessException("景点编码【" + scenic.getScenicCode() + "】已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = WdsOperatorUtil.currentUsername();
        scenic.setId(null);
        scenic.setCreateBy(operator);
        scenic.setCreateTime(now);
        scenic.setUpdateBy(operator);
        scenic.setUpdateTime(now);
        scenic.setDelFlag(0);
        if (baseMapper.insert(scenic) != 1) {
            throw new WdsBusinessException("新增景点失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScenic(WdsScenic scenic) {
        if (scenic == null || !StringUtils.hasText(scenic.getId())) {
            throw new WdsBusinessException("景点ID不能为空");
        }
        WdsScenic existing = baseMapper.selectById(scenic.getId());
        if (existing == null) {
            throw new WdsBusinessException("景点不存在或已删除");
        }
        normalize(scenic);
        validateTime(scenic);
        Long sameCode = baseMapper.selectCount(new LambdaQueryWrapper<WdsScenic>()
                .eq(WdsScenic::getScenicCode, scenic.getScenicCode())
                .ne(WdsScenic::getId, scenic.getId()));
        if (sameCode != null && sameCode > 0) {
            throw new WdsBusinessException("景点编码【" + scenic.getScenicCode() + "】已存在");
        }
        existing.setScenicName(scenic.getScenicName());
        existing.setScenicCode(scenic.getScenicCode());
        existing.setOpenTime(scenic.getOpenTime());
        existing.setCloseTime(scenic.getCloseTime());
        existing.setDailyCapacity(scenic.getDailyCapacity());
        existing.setStatus(scenic.getStatus());
        existing.setUpdateBy(WdsOperatorUtil.currentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        if (baseMapper.updateById(existing) != 1) {
            throw new WdsBusinessException("修改景点失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScenic(String id) {
        if (!StringUtils.hasText(id)) {
            throw new WdsBusinessException("景点ID不能为空");
        }
        WdsScenic existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new WdsBusinessException("景点不存在或已删除");
        }
        Long childTypes = ticketTypeMapper.selectCount(new LambdaQueryWrapper<WdsTicketType>()
                .eq(WdsTicketType::getScenicId, id));
        if (childTypes != null && childTypes > 0) {
            throw new WdsBusinessException("该景点下存在票种，请先删除票种及库存后再删除景点");
        }
        baseMapper.deleteById(id);
    }

    private void normalize(WdsScenic scenic) {
        scenic.setScenicName(trim(scenic.getScenicName()));
        scenic.setScenicCode(trim(scenic.getScenicCode()).toUpperCase());
    }

    private void validateTime(WdsScenic scenic) {
        if (scenic.getOpenTime() != null && scenic.getCloseTime() != null
                && !scenic.getCloseTime().isAfter(scenic.getOpenTime())) {
            throw new WdsBusinessException("关闭时间必须晚于开放时间");
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
