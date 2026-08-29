package com.zhiqusocial.dto;

import lombok.Data;

@Data
public class AdminDashboardVO {
    private Long userCount;
    private Long postCount;
    private Long activityCount;
    private Long commentCount;
    private Long pendingActivityCount;
}
