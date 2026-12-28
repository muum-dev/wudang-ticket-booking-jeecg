package org.jeecg.modules.wds.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.wds.dto.WdsTicketSlotQuery;
import org.jeecg.modules.wds.entity.WdsTicketSlot;
import org.jeecg.modules.wds.service.IWdsTicketSlotService;
import org.jeecg.modules.wds.vo.WdsTicketSlotVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 分时库存管理：维护批次与可售量；sold/locked 只能由下单/支付/退票 SQL 变更，禁止手工编辑。
 */
@Slf4j
@RestController
@RequestMapping("/wds/wdsTicketSlot")
public class WdsTicketSlotController {

    @Autowired
    private IWdsTicketSlotService wdsTicketSlotService;

    @GetMapping("/list")
    public Result<IPage<WdsTicketSlotVO>> queryPageList(WdsTicketSlotQuery query,
                                                        @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                        @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<WdsTicketSlotVO> page = new Page<>(Math.max(pageNo, 1), Math.min(Math.max(pageSize, 1), 100));
        return Result.ok(wdsTicketSlotService.queryPage(page, query));
    }

    @GetMapping("/queryById")
    public Result<WdsTicketSlotVO> queryById(@RequestParam(name = "id") String id) {
        WdsTicketSlotVO slot = wdsTicketSlotService.getSlotDetail(id);
        if (slot == null) {
            return Result.error("库存批次不存在或已删除");
        }
        return Result.ok(slot);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody @Valid WdsTicketSlot ticketSlot) {
        wdsTicketSlotService.saveSlot(ticketSlot);
        return Result.OK("添加成功");
    }

    @PostMapping("/edit")
    public Result<String> edit(@RequestBody @Valid WdsTicketSlot ticketSlot) {
        wdsTicketSlotService.updateSlot(ticketSlot);
        return Result.OK("修改成功");
    }

    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        wdsTicketSlotService.deleteSlot(id);
        return Result.OK("删除成功");
    }

    /**
     * C 端查询某票种某天的库存批次。
     * SLOT 票种返回各时段；GLOBAL 票种返回一条 00:00:00-23:59:59 的全天库存池（前端不展示时段选择）。
     * includeAll=true 时同时返回已售罄 / 已关闭批次（预约页用于置灰展示，默认 false 仅返回可售批次）。
     */
    @GetMapping("/available")
    public Result<List<WdsTicketSlotVO>> available(@RequestParam(name = "ticketTypeId") String ticketTypeId,
                                                   @RequestParam(name = "bizDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate bizDate,
                                                   @RequestParam(name = "includeAll", defaultValue = "false") boolean includeAll) {
        return Result.ok(wdsTicketSlotService.listAvailable(ticketTypeId, bizDate, includeAll));
    }
}
