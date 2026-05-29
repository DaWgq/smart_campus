package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.Attendance;
import com.smartcampus.service.AttendanceService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/page")
    public Result<PageResult<Attendance>> page(PageQuery query, String keyword, String attendDate) {
        Page<Attendance> page = new Page<>(query.getCurrent(), query.getPageSize());
        java.time.LocalDate date = (attendDate != null && !attendDate.isEmpty()) ? java.time.LocalDate.parse(attendDate) : null;
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<Attendance>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(Attendance::getStudentNo, keyword).or()
                        .like(Attendance::getStudentName, keyword))
                .eq(date != null, Attendance::getAttendDate, date)
                .orderByDesc(Attendance::getAttendDate);
        attendanceService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Attendance>> list() {
        return Result.ok(attendanceService.list());
    }

    @PostMapping
    public Result<?> save(@RequestBody Attendance attendance) {
        attendanceService.save(attendance);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Attendance attendance) {
        attendanceService.updateById(attendance);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        attendanceService.removeById(id);
        return Result.ok();
    }
}
