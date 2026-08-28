package com.zhiqusocial.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhiqusocial.entity.Post;

public interface PostService extends IService<Post> {

    /** 发布帖子 */
    Post createPost(Long userId, Post post);

    /** 分页查询帖子列表；keyword 模糊匹配标题/内容/城市 */
    Page<Post> getPostList(Integer pageNum, Integer pageSize, String city, String keyword);

    /** 获取帖子详情；userId 可为空，用于标记当前用户是否已点赞 */
    Post getPostDetail(Long id, Long userId);
}
