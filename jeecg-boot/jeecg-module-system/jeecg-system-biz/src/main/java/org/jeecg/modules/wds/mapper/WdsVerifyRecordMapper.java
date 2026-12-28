package org.jeecg.modules.wds.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wds.dto.WdsVerifyRecordQuery;
import org.jeecg.modules.wds.entity.WdsVerifyRecord;
import org.jeecg.modules.wds.vo.WdsVerifyRecordVO;

@Mapper
public interface WdsVerifyRecordMapper extends BaseMapper<WdsVerifyRecord> {

    /** 核销记录分页：关联票明细、订单、票种、景点、库存批次 */
    IPage<WdsVerifyRecordVO> selectRecordPage(Page<WdsVerifyRecordVO> page, @Param("query") WdsVerifyRecordQuery query);

    /** 核销记录详情 */
    WdsVerifyRecordVO selectRecordDetail(@Param("id") String id);
}
