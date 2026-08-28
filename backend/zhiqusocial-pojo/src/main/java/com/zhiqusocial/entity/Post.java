package com.zhiqusocial.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("post")
public class Post {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String title;

    private String content;

    private String images;

    /** 封面图 URL */
    private String coverImage;

    private String city;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 非数据库字段 — 发布者昵称 */
    @TableField(exist = false)
    private String nickname;

    /** 非数据库字段 — 发布者头像 */
    @TableField(exist = false)
    private String avatar;

    /** 非数据库字段 — 当前登录用户是否已点赞 */
    @TableField(exist = false)
    private Boolean liked;
}
