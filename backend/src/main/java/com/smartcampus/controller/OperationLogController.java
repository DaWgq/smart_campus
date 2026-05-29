package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.OperationLog;
import com.smartcampus.service.OperationLogService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operation-log")
public class OperationLogController {

    private final OperationLogService operationLogService;

    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public Result<PageResult<OperationLog>> page(PageQuery query, String keyword) {
        Page<OperationLog> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(keyword != null && !keyword.isEmpty(), w ->
                w.like(OperationLog::getUsername, keyword).or().like(OperationLog::getDescription, keyword));
        wrapper.orderByDesc(OperationLog::getCreateTime);
        operationLogService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }
}
