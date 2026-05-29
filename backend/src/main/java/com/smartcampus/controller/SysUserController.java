package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.SysUser;
import com.smartcampus.service.SysUserService;
import cn.hutool.crypto.digest.BCrypt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sys-user")
public class SysUserController {

    private final SysUserService sysUserService;

    public SysUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @GetMapping("/page")
    public Result<PageResult<SysUser>> page(PageQuery query, String keyword) {
        Page<SysUser> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(keyword != null && !keyword.isEmpty(), w ->
                w.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword));
        sysUserService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<SysUser>> list() {
        return Result.ok(sysUserService.list());
    }

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.ok(sysUserService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody SysUser user) {
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        sysUserService.save(user);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody SysUser user) {
        user.setPassword(null);
        sysUserService.updateById(user);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.ok();
    }
}
