package org.jeecg.modules.wds.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.wds.dto.WdsVerifyRecordQuery;
import org.jeecg.modules.wds.service.IWdsVerifyRecordService;
import org.jeecg.modules.wds.vo.WdsVerifyRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 核销记录查询（只增不改，后台只读）。
 */
@Slf4j
@RestController
@RequestMapping("/wds/wdsVerifyRecord")
public class WdsVerifyRecordController {

    @Autowired
    private IWdsVerifyRecordService wdsVerifyRecordService;

    @GetMapping("/list")
    public Result<IPage<WdsVerifyRecordVO>> queryPageList(WdsVerifyRecordQuery query,
                                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<WdsVerifyRecordVO> page = new Page<>(Math.max(pageNo, 1), Math.min(Math.max(pageSize, 1), 100));
        return Result.ok(wdsVerifyRecordService.queryRecordPage(page, query));
    }

    @GetMapping("/queryById")
    public Result<WdsVerifyRecordVO> queryById(@RequestParam(name = "id") String id) {
        WdsVerifyRecordVO record = wdsVerifyRecordService.getRecordDetail(id);
        if (record == null) {
            return Result.error("核销记录不存在");
        }
        return Result.ok(record);
    }
}
