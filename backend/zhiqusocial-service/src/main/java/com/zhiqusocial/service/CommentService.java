package com.zhiqusocial.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiqusocial.entity.Comment;

public interface CommentService {

    Comment addComment(Long userId, Long postId, String content);

    Page<Comment> listComments(Long postId, Integer pageNum, Integer pageSize);

    void deleteComment(Long userId, Long commentId);
}
