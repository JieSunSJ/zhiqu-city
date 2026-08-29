package com.zhiqusocial.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiqusocial.dto.AdminDashboardVO;
import com.zhiqusocial.dto.Result;
import com.zhiqusocial.entity.Activity;
import com.zhiqusocial.entity.Post;
import com.zhiqusocial.entity.User;
import com.zhiqusocial.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    private Long adminId(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        adminService.requireAdmin(userId);
        return userId;
    }

    @GetMapping("/dashboard")
    public Result<AdminDashboardVO> dashboard(Authentication authentication) {
        adminId(authentication);
        return Result.ok(adminService.dashboard());
    }

    @GetMapping("/users")
    public Result<Page<User>> users(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            Authentication authentication) {
        adminId(authentication);
        return Result.ok(adminService.listUsers(pageNum, pageSize, keyword));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body,
            Authentication authentication) {
        adminId(authentication);
        adminService.updateUserStatus(id, body.get("status"));
        return Result.ok();
    }

    @GetMapping("/posts")
    public Result<Page<Post>> posts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            Authentication authentication) {
        adminId(authentication);
        return Result.ok(adminService.listPosts(pageNum, pageSize, keyword));
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(@PathVariable Long id, Authentication authentication) {
        adminId(authentication);
        adminService.deletePost(id);
        return Result.ok();
    }

    @GetMapping("/activities")
    public Result<Page<Activity>> activities(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            Authentication authentication) {
        adminId(authentication);
        return Result.ok(adminService.listActivities(pageNum, pageSize, status, keyword));
    }

    @PutMapping("/activities/{id}/status")
    public Result<Void> updateActivityStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body,
            Authentication authentication) {
        adminId(authentication);
        adminService.updateActivityStatus(id, body.get("status"));
        return Result.ok();
    }
}
