package org.jeecg.modules.wds.vo;

import org.jeecg.modules.wds.entity.WdsOrder;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单主表 + 票明细列表（主子表嵌套结果）。
 */
public class WdsOrderVO extends WdsOrder {

    private static final long serialVersionUID = 1L;

    private List<WdsOrderItemVO> orderItems = new ArrayList<>();

    public List<WdsOrderItemVO> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<WdsOrderItemVO> orderItems) {
        this.orderItems = orderItems;
    }
}
