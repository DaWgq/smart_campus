package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.CourseSelection;
import com.smartcampus.service.CourseSelectionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/course-selection")
public class CourseSelectionController {

    private final CourseSelectionService courseSelectionService;

    public CourseSelectionController(CourseSelectionService courseSelectionService) {
        this.courseSelectionService = courseSelectionService;
    }

    @GetMapping("/page")
    public Result<PageResult<CourseSelection>> page(PageQuery query, Long studentId, Long courseId) {
        Page<CourseSelection> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<CourseSelection> wrapper = new LambdaQueryWrapper<CourseSelection>()
                .eq(studentId != null, CourseSelection::getStudentId, studentId)
                .eq(courseId != null, CourseSelection::getCourseId, courseId);
        courseSelectionService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<CourseSelection>> list() {
        return Result.ok(courseSelectionService.list());
    }

    @PostMapping
    public Result<?> save(@RequestBody CourseSelection selection) {
        courseSelectionService.save(selection);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseSelectionService.removeById(id);
        return Result.ok();
    }
}
