package com.zhiqusocial.controller;

import com.zhiqusocial.dto.Result;
import com.zhiqusocial.entity.User;
import com.zhiqusocial.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/info")
    public Result<User> getUserInfo(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userService.getUserById(userId);
        return Result.ok(user);
    }

    @PutMapping("/info")
    public Result<User> updateUserInfo(@RequestBody User user, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        user.setId(userId);
        // 不允许修改用户名、密码、角色
        user.setUsername(null);
        user.setPassword(null);
        user.setRole(null);
        userService.updateById(user);
        return Result.ok(userService.getUserById(userId));
    }
}
