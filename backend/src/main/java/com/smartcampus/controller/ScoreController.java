package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.PageQuery;
import com.smartcampus.common.PageResult;
import com.smartcampus.common.Result;
import com.smartcampus.entity.Score;
import com.smartcampus.service.ScoreService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/score")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @GetMapping("/page")
    public Result<PageResult<Score>> page(PageQuery query, String keyword, Long courseId) {
        Page<Score> page = new Page<>(query.getCurrent(), query.getPageSize());
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<Score>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(Score::getStudentNo, keyword).or()
                        .like(Score::getStudentName, keyword))
                .eq(courseId != null, Score::getCourseId, courseId);
        scoreService.page(page, wrapper);
        return Result.ok(PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), page.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Score>> list() {
        return Result.ok(scoreService.list());
    }

    @GetMapping("/{id}")
    public Result<Score> getById(@PathVariable Long id) {
        return Result.ok(scoreService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Score score) {
        scoreService.save(score);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Score score) {
        scoreService.updateById(score);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        scoreService.removeById(id);
        return Result.ok();
    }
}
