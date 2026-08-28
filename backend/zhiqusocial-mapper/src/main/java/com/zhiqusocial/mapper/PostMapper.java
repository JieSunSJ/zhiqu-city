package com.zhiqusocial.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiqusocial.entity.Post;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
}
