package org.jeecg.modules.wds.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.wds.dto.WdsVerifyRecordQuery;
import org.jeecg.modules.wds.entity.WdsVerifyRecord;
import org.jeecg.modules.wds.vo.WdsVerifyRecordVO;

public interface IWdsVerifyRecordService extends IService<WdsVerifyRecord> {

    IPage<WdsVerifyRecordVO> queryRecordPage(Page<WdsVerifyRecordVO> page, WdsVerifyRecordQuery query);

    WdsVerifyRecordVO getRecordDetail(String id);
}
