package com.zhiqusocial.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiqusocial.dto.Result;
import com.zhiqusocial.entity.Activity;
import com.zhiqusocial.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping
    public Result<Page<Activity>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String keyword) {
        Page<Activity> page = activityService.getActivityList(pageNum, pageSize, city, keyword);
        return Result.ok(page);
    }

    @GetMapping("/{id}")
    public Result<Activity> detail(@PathVariable Long id, Authentication authentication) {
        Activity activity = activityService.getActivityDetail(id, currentUserId(authentication));
        return Result.ok(activity);
    }

    @PostMapping
    public Result<Activity> create(@RequestBody Activity activity, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Activity result = activityService.createActivity(userId, activity);
        return Result.ok(result);
    }

    @PostMapping("/{id}/join")
    public Result<Void> join(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        activityService.joinActivity(id, userId);
        return Result.ok();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        activityService.cancelJoin(id, userId);
        return Result.ok();
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof Long) {
            return (Long) principal;
        }
        return null;
    }
}
