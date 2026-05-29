package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.Course;
import com.smartcampus.service.CourseService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/course")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/page")
    public Result<PageResult<Course>> page(PageQuery query, String keyword) {
        Page<Course> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<Course>()
                .like(keyword != null, Course::getCourseName, keyword);
        courseService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Course>> list() {
        return Result.ok(courseService.list());
    }

    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return Result.ok(courseService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Course course) {
        courseService.save(course);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Course course) {
        courseService.updateById(course);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseService.removeById(id);
        return Result.ok();
    }
}
