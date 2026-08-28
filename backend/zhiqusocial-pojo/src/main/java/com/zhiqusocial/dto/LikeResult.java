package com.zhiqusocial.dto;

import lombok.Data;

@Data
public class LikeResult {

    /** 当前是否已点赞 */
    private Boolean liked;

    /** 最新点赞数 */
    private Integer likeCount;

    public static LikeResult of(boolean liked, int likeCount) {
        LikeResult r = new LikeResult();
        r.liked = liked;
        r.likeCount = likeCount;
        return r;
    }
}
