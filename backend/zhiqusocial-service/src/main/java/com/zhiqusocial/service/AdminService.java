package com.zhiqusocial.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiqusocial.dto.AdminDashboardVO;
import com.zhiqusocial.entity.Activity;
import com.zhiqusocial.entity.Post;
import com.zhiqusocial.entity.User;

public interface AdminService {

    void requireAdmin(Long userId);

    AdminDashboardVO dashboard();

    Page<User> listUsers(Integer pageNum, Integer pageSize, String keyword);

    void updateUserStatus(Long userId, Integer status);

    Page<Post> listPosts(Integer pageNum, Integer pageSize, String keyword);

    void deletePost(Long postId);

    Page<Activity> listActivities(Integer pageNum, Integer pageSize, Integer status, String keyword);

    void updateActivityStatus(Long activityId, Integer status);
}
