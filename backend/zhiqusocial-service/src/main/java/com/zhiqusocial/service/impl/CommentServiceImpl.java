package com.zhiqusocial.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiqusocial.entity.Comment;
import com.zhiqusocial.entity.Post;
import com.zhiqusocial.entity.User;
import com.zhiqusocial.mapper.CommentMapper;
import com.zhiqusocial.mapper.PostMapper;
import com.zhiqusocial.mapper.UserMapper;
import com.zhiqusocial.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public Comment addComment(Long userId, Long postId, String content) {
        if (!StringUtils.hasText(content)) {
            throw new RuntimeException("评论内容不能为空");
        }
        String trimmed = content.trim();
        if (trimmed.length() > 500) {
            throw new RuntimeException("评论最多500字");
        }

        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(trimmed);
        commentMapper.insert(comment);

        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, postId)
                .setSql("comment_count = comment_count + 1"));

        fillUser(comment);
        return comment;
    }

    @Override
    public Page<Comment> listComments(Long postId, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getPostId, postId)
                .orderByDesc(Comment::getCreateTime);

        Page<Comment> page = commentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(this::fillUser);
        return page;
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("只能删除自己的评论");
        }

        commentMapper.deleteById(commentId);
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, comment.getPostId())
                .setSql("comment_count = GREATEST(comment_count - 1, 0)"));
    }

    private void fillUser(Comment comment) {
        User user = userMapper.selectById(comment.getUserId());
        if (user != null) {
            comment.setNickname(user.getNickname());
            comment.setAvatar(user.getAvatar());
        }
    }
}
