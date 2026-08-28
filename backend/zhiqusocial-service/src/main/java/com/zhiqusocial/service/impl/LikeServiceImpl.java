package com.zhiqusocial.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zhiqusocial.dto.LikeResult;
import com.zhiqusocial.entity.Post;
import com.zhiqusocial.entity.PostLike;
import com.zhiqusocial.mapper.PostLikeMapper;
import com.zhiqusocial.mapper.PostMapper;
import com.zhiqusocial.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private static final String USERS_KEY = "zq:post:like:users:";
    private static final String COUNT_KEY = "zq:post:like:count:";
    private static final Duration CACHE_TTL = Duration.ofDays(7);

    private final PostLikeMapper postLikeMapper;
    private final PostMapper postMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional
    public LikeResult toggleLike(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        warmCache(postId);

        String uid = String.valueOf(userId);
        String usersKey = usersKey(postId);
        String countKey = countKey(postId);

        Boolean alreadyLiked = stringRedisTemplate.opsForSet().isMember(usersKey, uid);
        boolean liked;
        if (Boolean.TRUE.equals(alreadyLiked)) {
            stringRedisTemplate.opsForSet().remove(usersKey, uid);
            Long after = stringRedisTemplate.opsForValue().decrement(countKey);
            if (after != null && after < 0) {
                stringRedisTemplate.opsForValue().set(countKey, "0");
            }
            removeLikeFromDb(userId, postId);
            liked = false;
        } else {
            Long added = stringRedisTemplate.opsForSet().add(usersKey, uid);
            if (added != null && added > 0) {
                stringRedisTemplate.opsForValue().increment(countKey);
                insertLikeToDb(userId, postId);
            }
            liked = true;
        }

        refreshTtl(postId);
        return LikeResult.of(liked, readCount(postId));
    }

    @Override
    public boolean isLiked(Long userId, Long postId) {
        if (userId == null || postId == null) {
            return false;
        }
        warmCache(postId);
        Boolean member = stringRedisTemplate.opsForSet().isMember(usersKey(postId), String.valueOf(userId));
        return Boolean.TRUE.equals(member);
    }

    @Override
    public int getLikeCount(Long postId) {
        if (postId == null) {
            return 0;
        }
        warmCache(postId);
        return readCount(postId);
    }

    /** count 键存在表示已热；否则从 MySQL 回填 Redis */
    private void warmCache(Long postId) {
        String countKey = countKey(postId);
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(countKey))) {
            return;
        }

        List<PostLike> likes = postLikeMapper.selectList(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getPostId, postId)
                .select(PostLike::getUserId));

        int count = likes.size();
        if (!likes.isEmpty()) {
            String[] userIds = likes.stream()
                    .map(PostLike::getUserId)
                    .map(String::valueOf)
                    .toArray(String[]::new);
            stringRedisTemplate.opsForSet().add(usersKey(postId), userIds);
        }
        stringRedisTemplate.opsForValue().set(countKey, String.valueOf(count));
        refreshTtl(postId);

        Post post = postMapper.selectById(postId);
        if (post != null && (post.getLikeCount() == null || post.getLikeCount() != count)) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, postId)
                    .set(Post::getLikeCount, count));
        }
    }

    private void insertLikeToDb(Long userId, Long postId) {
        PostLike like = new PostLike();
        like.setPostId(postId);
        like.setUserId(userId);
        like.setCreateTime(LocalDateTime.now());
        try {
            postLikeMapper.insert(like);
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, postId)
                    .setSql("like_count = like_count + 1"));
        } catch (DuplicateKeyException e) {
            // Redis 已成功，DB 已有记录则忽略
        }
    }

    private void removeLikeFromDb(Long userId, Long postId) {
        postLikeMapper.delete(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, userId));
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, postId)
                .setSql("like_count = GREATEST(like_count - 1, 0)"));
    }

    private int readCount(Long postId) {
        String val = stringRedisTemplate.opsForValue().get(countKey(postId));
        if (val == null) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(val));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void refreshTtl(Long postId) {
        stringRedisTemplate.expire(usersKey(postId), CACHE_TTL);
        stringRedisTemplate.expire(countKey(postId), CACHE_TTL);
    }

    private static String usersKey(Long postId) {
        return USERS_KEY + postId;
    }

    private static String countKey(Long postId) {
        return COUNT_KEY + postId;
    }
}
