package org.jeecg.modules.wds.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.wds.dto.WdsVerifyRecordQuery;
import org.jeecg.modules.wds.entity.WdsVerifyRecord;
import org.jeecg.modules.wds.mapper.WdsVerifyRecordMapper;
import org.jeecg.modules.wds.service.IWdsVerifyRecordService;
import org.jeecg.modules.wds.vo.WdsVerifyRecordVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class WdsVerifyRecordServiceImpl extends ServiceImpl<WdsVerifyRecordMapper, WdsVerifyRecord> implements IWdsVerifyRecordService {

    @Override
    public IPage<WdsVerifyRecordVO> queryRecordPage(Page<WdsVerifyRecordVO> page, WdsVerifyRecordQuery query) {
        return baseMapper.selectRecordPage(page, query);
    }

    @Override
    public WdsVerifyRecordVO getRecordDetail(String id) {
        if (!StringUtils.hasText(id)) {
            return null;
        }
        return baseMapper.selectRecordDetail(id);
    }
}
