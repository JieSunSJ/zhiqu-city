package com.zhiqusocial.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhiqusocial.dto.LoginRequest;
import com.zhiqusocial.dto.RegisterRequest;
import com.zhiqusocial.entity.User;

public interface UserService extends IService<User> {

    /** 用户注册，返回JWT Token */
    String register(RegisterRequest request);

    /** 用户登录，返回JWT Token */
    String login(LoginRequest request);

    /** 根据ID获取用户 */
    User getUserById(Long id);
}
