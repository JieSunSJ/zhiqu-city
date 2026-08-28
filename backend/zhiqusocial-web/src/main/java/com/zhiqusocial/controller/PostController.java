package com.zhiqusocial.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiqusocial.dto.CommentRequest;
import com.zhiqusocial.dto.LikeResult;
import com.zhiqusocial.dto.Result;
import com.zhiqusocial.entity.Comment;
import com.zhiqusocial.entity.Post;
import com.zhiqusocial.service.CommentService;
import com.zhiqusocial.service.LikeService;
import com.zhiqusocial.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final LikeService likeService;
    private final CommentService commentService;

    @GetMapping
    public Result<Page<Post>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String keyword) {
        Page<Post> page = postService.getPostList(pageNum, pageSize, city, keyword);
        return Result.ok(page);
    }

    @GetMapping("/{id}")
    public Result<Post> detail(@PathVariable Long id, Authentication authentication) {
        Post post = postService.getPostDetail(id, currentUserId(authentication));
        return Result.ok(post);
    }

    @PostMapping
    public Result<Post> create(@RequestBody Post post, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Post result = postService.createPost(userId, post);
        return Result.ok(result);
    }

    /** 切换点赞 */
    @PostMapping("/{id}/like")
    public Result<LikeResult> toggleLike(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.ok(likeService.toggleLike(userId, id));
    }

    /** 评论列表 */
    @GetMapping("/{id}/comments")
    public Result<Page<Comment>> comments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.ok(commentService.listComments(id, pageNum, pageSize));
    }

    /** 发表评论 */
    @PostMapping("/{id}/comments")
    public Result<Comment> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Comment comment = commentService.addComment(userId, id, request.getContent());
        return Result.ok(comment);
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
