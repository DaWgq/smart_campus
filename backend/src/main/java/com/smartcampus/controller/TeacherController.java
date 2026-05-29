package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.Teacher;
import com.smartcampus.service.TeacherService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/page")
    public Result<PageResult<Teacher>> page(PageQuery query, String keyword, String department) {
        Page<Teacher> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<Teacher>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(Teacher::getTeacherNo, keyword).or()
                        .like(Teacher::getName, keyword))
                .eq(department != null && !department.isEmpty(), Teacher::getDepartment, department);
        teacherService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Teacher>> list() {
        return Result.ok(teacherService.list());
    }

    @GetMapping("/{id}")
    public Result<Teacher> getById(@PathVariable Long id) {
        return Result.ok(teacherService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Teacher teacher) {
        teacherService.save(teacher);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Teacher teacher) {
        teacherService.updateById(teacher);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        teacherService.removeById(id);
        return Result.ok();
    }
}
