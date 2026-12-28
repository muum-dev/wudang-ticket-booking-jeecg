package org.jeecg.modules.wds.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.wds.dto.WdsScenicQuery;
import org.jeecg.modules.wds.entity.WdsScenic;
import org.jeecg.modules.wds.service.IWdsScenicService;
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
 * 景点管理。Controller 只做参数接收与校验，业务在 ServiceImpl。
 */
@Slf4j
@RestController
@RequestMapping("/wds/wdsScenic")
public class WdsScenicController {

    @Autowired
    private IWdsScenicService wdsScenicService;

    @GetMapping("/list")
    public Result<IPage<WdsScenic>> queryPageList(WdsScenicQuery query,
                                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<WdsScenic> page = new Page<>(Math.max(pageNo, 1), Math.min(Math.max(pageSize, 1), 100));
        return Result.ok(wdsScenicService.queryPage(page, query));
    }

    @GetMapping("/queryById")
    public Result<WdsScenic> queryById(@RequestParam(name = "id") String id) {
        WdsScenic scenic = wdsScenicService.getById(id);
        if (scenic == null) {
            return Result.error("景点不存在或已删除");
        }
        return Result.ok(scenic);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody @Valid WdsScenic scenic) {
        wdsScenicService.saveScenic(scenic);
        return Result.OK("添加成功");
    }

    @PostMapping("/edit")
    public Result<String> edit(@RequestBody @Valid WdsScenic scenic) {
        wdsScenicService.updateScenic(scenic);
        return Result.OK("修改成功");
    }

    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        wdsScenicService.deleteScenic(id);
        return Result.OK("删除成功");
    }

    /** 启用景点下拉（C 端预约页与后台下拉共用） */
    @GetMapping("/listEnabled")
    public Result<List<WdsScenic>> listEnabled() {
        return Result.ok(wdsScenicService.listEnabled());
    }
}
