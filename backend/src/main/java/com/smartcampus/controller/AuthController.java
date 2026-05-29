package com.smartcampus.controller;

import com.smartcampus.common.Result;
import com.smartcampus.dto.LoginDto;
import com.smartcampus.service.SysUserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SysUserService sysUserService;

    public AuthController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDto dto) {
        String token = sysUserService.login(dto.getUsername(), dto.getPassword());
        return Result.ok(java.util.Map.of("token", token));
    }

    @GetMapping("/info")
    public Result<?> info() {
        Long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        var user = sysUserService.getById(userId);
        return Result.ok(java.util.Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "nickname", user.getNickname(),
                "avatar", user.getAvatar() != null ? user.getAvatar() : ""
        ));
    }
}
