package com.zhiqusocial.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiqusocial.dto.AdminDashboardVO;
import com.zhiqusocial.entity.Activity;
import com.zhiqusocial.entity.Comment;
import com.zhiqusocial.entity.Post;
import com.zhiqusocial.entity.User;
import com.zhiqusocial.mapper.ActivityMapper;
import com.zhiqusocial.mapper.CommentMapper;
import com.zhiqusocial.mapper.PostMapper;
import com.zhiqusocial.mapper.UserMapper;
import com.zhiqusocial.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final ActivityMapper activityMapper;
    private final CommentMapper commentMapper;

    @Override
    public void requireAdmin(Long userId) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        User user = userMapper.selectById(userId);
        if (user == null || user.getRole() == null || user.getRole() != 1) {
            throw new RuntimeException("无管理员权限");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
    }

    @Override
    public AdminDashboardVO dashboard() {
        AdminDashboardVO vo = new AdminDashboardVO();
        vo.setUserCount(userMapper.selectCount(null));
        vo.setPostCount(postMapper.selectCount(null));
        vo.setActivityCount(activityMapper.selectCount(null));
        vo.setCommentCount(commentMapper.selectCount(null));
        vo.setPendingActivityCount(activityMapper.selectCount(
                new LambdaQueryWrapper<Activity>().eq(Activity::getStatus, 0)));
        return vo;
    }

    @Override
    public Page<User> listUsers(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(User::getUsername, kw)
                    .or().like(User::getNickname, kw)
                    .or().like(User::getPhone, kw));
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> page = userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(u -> u.setPassword(null));
        return page;
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new RuntimeException("状态不合法");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getRole() != null && user.getRole() == 1 && status == 0) {
            throw new RuntimeException("不能禁用管理员账号");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public Page<Post> listPosts(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Post::getTitle, kw).or().like(Post::getContent, kw));
        }
        wrapper.orderByDesc(Post::getCreateTime);
        Page<Post> page = postMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(post -> {
            User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                post.setNickname(user.getNickname());
                post.setAvatar(user.getAvatar());
            }
        });
        return page;
    }

    @Override
    public void deletePost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        postMapper.deleteById(postId);
    }

    @Override
    public Page<Activity> listActivities(Integer pageNum, Integer pageSize, Integer status, String keyword) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Activity::getTitle, kw)
                    .or().like(Activity::getCity, kw)
                    .or().like(Activity::getAddress, kw));
        }
        wrapper.orderByDesc(Activity::getCreateTime);
        Page<Activity> page = activityMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(activity -> {
            User user = userMapper.selectById(activity.getUserId());
            if (user != null) {
                activity.setOrganizerName(user.getNickname());
            }
        });
        return page;
    }

    @Override
    public void updateActivityStatus(Long activityId, Integer status) {
        if (status == null || status < 0 || status > 3) {
            throw new RuntimeException("状态不合法");
        }
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        activity.setStatus(status);
        activityMapper.updateById(activity);
    }
}
