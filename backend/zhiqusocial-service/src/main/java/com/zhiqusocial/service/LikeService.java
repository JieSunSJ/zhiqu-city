package com.zhiqusocial.service;

import com.zhiqusocial.dto.LikeResult;

public interface LikeService {

    /** 切换点赞：未赞则赞，已赞则取消（Redis 热路径 + MySQL 持久化） */
    LikeResult toggleLike(Long userId, Long postId);

    /** 当前用户是否已点赞该帖 */
    boolean isLiked(Long userId, Long postId);

    /** 点赞数（优先 Redis，冷启动从 DB 回填） */
    int getLikeCount(Long postId);
}
