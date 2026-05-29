package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.Student;
import com.smartcampus.service.StudentService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/page")
    public Result<PageResult<Student>> page(PageQuery query, String keyword, Long classId, String status) {
        Page<Student> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<Student>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(Student::getStudentNo, keyword).or()
                        .like(Student::getName, keyword))
                .eq(classId != null, Student::getClassId, classId)
                .eq(status != null && !status.isEmpty(), Student::getStatus, status);
        studentService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Student>> list() {
        return Result.ok(studentService.list());
    }

    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        return Result.ok(studentService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Student student) {
        studentService.save(student);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Student student) {
        studentService.updateById(student);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        studentService.removeById(id);
        return Result.ok();
    }
}
