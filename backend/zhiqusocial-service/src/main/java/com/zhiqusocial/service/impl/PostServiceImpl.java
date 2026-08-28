package com.zhiqusocial.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhiqusocial.entity.Post;
import com.zhiqusocial.entity.User;
import com.zhiqusocial.mapper.PostMapper;
import com.zhiqusocial.mapper.UserMapper;
import com.zhiqusocial.service.LikeService;
import com.zhiqusocial.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final UserMapper userMapper;
    private final LikeService likeService;

    @Override
    public Post createPost(Long userId, Post post) {
        post.setUserId(userId);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        baseMapper.insert(post);
        return post;
    }

    @Override
    public Page<Post> getPostList(Integer pageNum, Integer pageSize, String city, String keyword) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(city)) {
            wrapper.like(Post::getCity, city.trim());
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w
                    .like(Post::getTitle, kw)
                    .or()
                    .like(Post::getContent, kw)
                    .or()
                    .like(Post::getCity, kw));
        }
        wrapper.orderByDesc(Post::getCreateTime);

        Page<Post> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        page.getRecords().forEach(post -> {
            User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                post.setNickname(user.getNickname());
                post.setAvatar(user.getAvatar());
            }
            post.setLikeCount(likeService.getLikeCount(post.getId()));
        });

        return page;
    }

    @Override
    public Post getPostDetail(Long id, Long userId) {
        Post post = baseMapper.selectById(id);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        post.setViewCount(post.getViewCount() + 1);
        baseMapper.updateById(post);

        User user = userMapper.selectById(post.getUserId());
        if (user != null) {
            post.setNickname(user.getNickname());
            post.setAvatar(user.getAvatar());
        }

        post.setLiked(likeService.isLiked(userId, id));
        post.setLikeCount(likeService.getLikeCount(id));
        return post;
    }
}
