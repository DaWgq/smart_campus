package com.smartcampus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    String login(String username, String password);
    void updatePassword(Long userId, String oldPwd, String newPwd);
}
