package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.Notice;
import com.smartcampus.service.NoticeService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping("/page")
    public Result<PageResult<Notice>> page(PageQuery query, String keyword) {
        Page<Notice> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .like(keyword != null, Notice::getTitle, keyword)
                .orderByDesc(Notice::getIsTop, Notice::getCreateTime);
        noticeService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Notice>> list() {
        return Result.ok(noticeService.list());
    }

    @GetMapping("/latest")
    public Result<List<Notice>> latest() {
        Page<Notice> page = new Page<>(1, 5);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .orderByDesc(Notice::getCreateTime);
        noticeService.page(page, wrapper);
        return Result.ok(page.getRecords());
    }

    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.ok(noticeService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Notice notice) {
        noticeService.updateById(notice);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.ok();
    }
}
