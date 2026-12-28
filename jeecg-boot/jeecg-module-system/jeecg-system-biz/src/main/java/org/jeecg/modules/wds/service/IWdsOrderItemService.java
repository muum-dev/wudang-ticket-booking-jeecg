package org.jeecg.modules.wds.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.wds.dto.WdsOrderItemQuery;
import org.jeecg.modules.wds.dto.WdsVerifyDTO;
import org.jeecg.modules.wds.entity.WdsOrderItem;
import org.jeecg.modules.wds.vo.WdsOrderItemVO;
import org.jeecg.modules.wds.vo.WdsOrderVO;
import org.jeecg.modules.wds.vo.WdsVerifyRecordVO;

public interface IWdsOrderItemService extends IService<WdsOrderItem> {

    /** 票明细分页（JOIN 票种带出 type_name） */
    IPage<WdsOrderItemVO> queryItemPage(Page<WdsOrderItemVO> page, WdsOrderItemQuery query);

    WdsOrderItemVO getItemDetail(String id);

    /** B3 核销：状态校验 + 条件 UPDATE + 写唯一核销记录 */
    WdsVerifyRecordVO verify(WdsVerifyDTO dto);

    /**
     * B4 退票（整单退票）：校验订单下全部票明细均未核销后，
     * 逐张回补库存、更新票明细为已退票、订单为已退票。
     */
    WdsOrderVO refund(String itemId);
}
