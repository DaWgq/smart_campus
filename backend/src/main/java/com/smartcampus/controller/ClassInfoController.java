package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.ClassInfo;
import com.smartcampus.service.ClassInfoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/class-info")
public class ClassInfoController {

    private final ClassInfoService classInfoService;

    public ClassInfoController(ClassInfoService classInfoService) {
        this.classInfoService = classInfoService;
    }

    @GetMapping("/page")
    public Result<PageResult<ClassInfo>> page(PageQuery query, String keyword) {
        Page<ClassInfo> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<ClassInfo>()
                .like(keyword != null, ClassInfo::getClassName, keyword);
        classInfoService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<ClassInfo>> list() {
        return Result.ok(classInfoService.list());
    }

    @GetMapping("/{id}")
    public Result<ClassInfo> getById(@PathVariable Long id) {
        return Result.ok(classInfoService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody ClassInfo classInfo) {
        classInfoService.save(classInfo);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody ClassInfo classInfo) {
        classInfoService.updateById(classInfo);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        classInfoService.removeById(id);
        return Result.ok();
    }
}
