package org.jeecg.modules.wds.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.wds.dto.WdsTicketTypeQuery;
import org.jeecg.modules.wds.entity.WdsTicketType;
import org.jeecg.modules.wds.service.IWdsTicketTypeService;
import org.jeecg.modules.wds.vo.WdsTicketTypeGroupVO;
import org.jeecg.modules.wds.vo.WdsTicketTypeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 票种管理。
 */
@Slf4j
@RestController
@RequestMapping("/wds/wdsTicketType")
public class WdsTicketTypeController {

    @Autowired
    private IWdsTicketTypeService wdsTicketTypeService;

    @GetMapping("/list")
    public Result<IPage<WdsTicketTypeVO>> queryPageList(WdsTicketTypeQuery query,
                                                        @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                        @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<WdsTicketTypeVO> page = new Page<>(Math.max(pageNo, 1), Math.min(Math.max(pageSize, 1), 100));
        return Result.ok(wdsTicketTypeService.queryPage(page, query));
    }

    @GetMapping("/queryById")
    public Result<WdsTicketTypeVO> queryById(@RequestParam(name = "id") String id) {
        WdsTicketTypeVO type = wdsTicketTypeService.getTypeDetail(id);
        if (type == null) {
            return Result.error("票种不存在或已删除");
        }
        return Result.ok(type);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody @Valid WdsTicketType ticketType) {
        wdsTicketTypeService.saveType(ticketType);
        return Result.OK("添加成功");
    }

    @PostMapping("/edit")
    public Result<String> edit(@RequestBody @Valid WdsTicketType ticketType) {
        wdsTicketTypeService.updateType(ticketType);
        return Result.OK("修改成功");
    }

    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        wdsTicketTypeService.deleteType(id);
        return Result.OK("删除成功");
    }

    /**
     * 启用票种下拉：scenicId 为空返回全部启用票种；
     * 带 scenicId 返回「该景点自己的启用票种 + 所有 GLOBAL 全场通用票」，GLOBAL 票不会因 scenic_id 过滤丢失。
     */
    @GetMapping("/listByScenic")
    public Result<List<WdsTicketTypeVO>> listByScenic(@RequestParam(name = "scenicId", required = false) String scenicId) {
        return Result.ok(wdsTicketTypeService.listEnabled(scenicId));
    }

    /**
     * 游客端票种：按 category_name 分组返回全部可售套餐，
     * 每个套餐包含 fee_desc（费用说明）、ticket_desc、advance_days、include_jinding、stock_mode、price、need_realname。
     */
    @GetMapping("/grouped")
    public Result<List<WdsTicketTypeGroupVO>> grouped(@RequestParam(name = "scenicId", required = false) String scenicId) {
        return Result.ok(wdsTicketTypeService.listGrouped(scenicId));
    }
}
