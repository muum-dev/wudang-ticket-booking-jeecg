package org.jeecg.modules.wds.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.wds.dto.WdsIdDTO;
import org.jeecg.modules.wds.dto.WdsOrderPlaceDTO;
import org.jeecg.modules.wds.dto.WdsOrderQuery;
import org.jeecg.modules.wds.service.IWdsOrderService;
import org.jeecg.modules.wds.vo.WdsOrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单主表接口：分页（含票明细）、详情、下单、支付、取消、删除。
 */
@Slf4j
@RestController
@RequestMapping("/wds/wdsOrder")
public class WdsOrderController {

    @Autowired
    private IWdsOrderService wdsOrderService;

    /** 订单分页：每条记录为 WdsOrderVO，内含 orderItems 票明细列表 */
    @GetMapping("/list")
    public Result<IPage<WdsOrderVO>> queryPageList(WdsOrderQuery query,
                                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<WdsOrderVO> page = new Page<>(Math.max(pageNo, 1), Math.min(Math.max(pageSize, 1), 50));
        return Result.ok(wdsOrderService.queryOrderPageWithItems(page, query));
    }

    @GetMapping("/queryById")
    public Result<WdsOrderVO> queryById(@RequestParam(name = "id") String id) {
        WdsOrderVO order = wdsOrderService.getOrderDetail(id);
        if (order == null) {
            return Result.error("订单不存在或已删除");
        }
        return Result.ok(order);
    }

    /** B1 下单（锁定库存），返回主子表嵌套的订单详情 */
    @PostMapping("/place")
    public Result<WdsOrderVO> placeOrder(@RequestBody @Valid WdsOrderPlaceDTO dto) {
        return Result.ok(wdsOrderService.placeOrder(dto));
    }

    /** B2 模拟支付（锁定转售出）：body {"id":"订单ID"} */
    @PostMapping("/pay")
    public Result<WdsOrderVO> pay(@RequestBody @Valid WdsIdDTO dto) {
        return Result.ok(wdsOrderService.pay(dto.getId()));
    }

    /** 取消待支付订单并释放锁定库存：body {"id":"订单ID"} */
    @PostMapping("/cancel")
    public Result<WdsOrderVO> cancel(@RequestBody @Valid WdsIdDTO dto) {
        return Result.ok(wdsOrderService.cancelOrder(dto.getId()));
    }

    /** 逻辑删除（仅已取消/已退票订单） */
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        wdsOrderService.deleteOrder(id);
        return Result.OK("删除成功");
    }
}
