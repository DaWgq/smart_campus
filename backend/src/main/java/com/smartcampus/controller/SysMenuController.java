package com.smartcampus.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.SysMenu;
import com.smartcampus.service.SysMenuService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sys-menu")
public class SysMenuController {

    private final SysMenuService sysMenuService;

    public SysMenuController(SysMenuService sysMenuService) {
        this.sysMenuService = sysMenuService;
    }

    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        return Result.ok(sysMenuService.getMenuTree());
    }

    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        return Result.ok(sysMenuService.list());
    }

    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.ok(sysMenuService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody SysMenu menu) {
        sysMenuService.updateById(menu);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysMenuService.removeById(id);
        return Result.ok();
    }
}
