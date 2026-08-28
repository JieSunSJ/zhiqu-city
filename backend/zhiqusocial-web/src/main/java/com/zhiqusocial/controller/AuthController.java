package com.zhiqusocial.controller;

import com.zhiqusocial.dto.LoginRequest;
import com.zhiqusocial.dto.RegisterRequest;
import com.zhiqusocial.dto.Result;
import com.zhiqusocial.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        String token = userService.register(request);
        return Result.ok(Map.of("token", token));
    }

    @PostMapping("/login")
    public Result<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        String token = userService.login(request);
        return Result.ok(Map.of("token", token));
    }
}
