package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.LeaveInfo;
import com.smartcampus.service.LeaveInfoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    private final LeaveInfoService leaveInfoService;

    public LeaveController(LeaveInfoService leaveInfoService) {
        this.leaveInfoService = leaveInfoService;
    }

    @GetMapping("/page")
    public Result<PageResult<LeaveInfo>> page(PageQuery query, String keyword, String auditStatus) {
        Page<LeaveInfo> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<LeaveInfo> wrapper = new LambdaQueryWrapper<LeaveInfo>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(LeaveInfo::getStudentNo, keyword).or()
                        .like(LeaveInfo::getStudentName, keyword))
                .eq(auditStatus != null && !auditStatus.isEmpty(), LeaveInfo::getAuditStatus, auditStatus)
                .orderByDesc(LeaveInfo::getCreateTime);
        leaveInfoService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<LeaveInfo>> list() {
        return Result.ok(leaveInfoService.list());
    }

    @GetMapping("/{id}")
    public Result<LeaveInfo> getById(@PathVariable Long id) {
        return Result.ok(leaveInfoService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody LeaveInfo leaveInfo) {
        leaveInfoService.save(leaveInfo);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody LeaveInfo leaveInfo) {
        leaveInfoService.updateById(leaveInfo);
        return Result.ok();
    }

    @PutMapping("/audit")
    public Result<?> audit(@RequestBody LeaveInfo leaveInfo) {
        leaveInfoService.updateById(leaveInfo);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        leaveInfoService.removeById(id);
        return Result.ok();
    }
}
