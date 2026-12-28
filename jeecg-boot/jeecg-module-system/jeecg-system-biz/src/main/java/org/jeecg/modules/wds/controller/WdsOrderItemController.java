package org.jeecg.modules.wds.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.wds.dto.WdsIdDTO;
import org.jeecg.modules.wds.dto.WdsOrderItemQuery;
import org.jeecg.modules.wds.dto.WdsVerifyDTO;
import org.jeecg.modules.wds.service.IWdsOrderItemService;
import org.jeecg.modules.wds.vo.WdsOrderItemVO;
import org.jeecg.modules.wds.vo.WdsOrderVO;
import org.jeecg.modules.wds.vo.WdsVerifyRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 票明细接口：分页（JOIN 票种带出 type_name）、详情、核销、退票。
 */
@Slf4j
@RestController
@RequestMapping("/wds/wdsOrderItem")
public class WdsOrderItemController {

    @Autowired
    private IWdsOrderItemService wdsOrderItemService;

    /** 票明细分页：每行带出 typeName、票种编码、景点、批次时间、订单号 */
    @GetMapping("/list")
    public Result<IPage<WdsOrderItemVO>> queryPageList(WdsOrderItemQuery query,
                                                       @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<WdsOrderItemVO> page = new Page<>(Math.max(pageNo, 1), Math.min(Math.max(pageSize, 1), 100));
        return Result.ok(wdsOrderItemService.queryItemPage(page, query));
    }

    @GetMapping("/queryById")
    public Result<WdsOrderItemVO> queryById(@RequestParam(name = "id") String id) {
        WdsOrderItemVO item = wdsOrderItemService.getItemDetail(id);
        if (item == null) {
            return Result.error("票明细不存在或已删除");
        }
        return Result.ok(item);
    }

    /**
     * B3 核销：body {"verifyCode":"WDS...","channel":"BACKEND"}
     * channel 可为 GATE / HANDHELD / BACKEND，缺省 BACKEND。
     */
    @PostMapping("/verify")
    public Result<WdsVerifyRecordVO> verify(@RequestBody @Valid WdsVerifyDTO dto) {
        return Result.ok(wdsOrderItemService.verify(dto));
    }

    /**
     * B4 退票（整单退票并回补库存）：body {"id":"订单下任意一张票明细ID"}。
     * 只有订单下全部票明细均未核销时才允许退票；全部票明细置为已退票，订单置为已退票。
     */
    @PostMapping("/refund")
    public Result<WdsOrderVO> refund(@RequestBody @Valid WdsIdDTO dto) {
        return Result.ok(wdsOrderItemService.refund(dto.getId()));
    }
}
