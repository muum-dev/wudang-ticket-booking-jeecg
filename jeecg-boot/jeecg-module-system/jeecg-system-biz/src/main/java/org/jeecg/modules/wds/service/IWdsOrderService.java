package org.jeecg.modules.wds.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.wds.dto.WdsOrderPlaceDTO;
import org.jeecg.modules.wds.dto.WdsOrderQuery;
import org.jeecg.modules.wds.entity.WdsOrder;
import org.jeecg.modules.wds.vo.WdsOrderVO;

public interface IWdsOrderService extends IService<WdsOrder> {

    /** B5 订单分页 + 主子表嵌套（每行订单内含 orderItems 票明细列表） */
    IPage<WdsOrderVO> queryOrderPageWithItems(Page<WdsOrderVO> page, WdsOrderQuery query);

    /** 订单详情（含票明细列表） */
    WdsOrderVO getOrderDetail(String id);

    /** B1 下单：条件 UPDATE 锁定库存 -> 写订单主表 -> 批量写票明细 */
    WdsOrderVO placeOrder(WdsOrderPlaceDTO dto);

    /** B2 支付：锁定转售出，订单待支付 -> 已支付 */
    WdsOrderVO pay(String id);

    /** 取消待支付订单：释放锁定库存 */
    WdsOrderVO cancelOrder(String id);

    /** 逻辑删除已取消/已退票订单（连同票明细） */
    void deleteOrder(String id);
}
