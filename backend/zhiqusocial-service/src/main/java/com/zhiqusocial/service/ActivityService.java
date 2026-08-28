package com.zhiqusocial.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhiqusocial.entity.Activity;

public interface ActivityService extends IService<Activity> {

    Activity createActivity(Long userId, Activity activity);

    Page<Activity> getActivityList(Integer pageNum, Integer pageSize, String city, String keyword);

    /** userId 可为空，用于标记当前用户是否已报名 */
    Activity getActivityDetail(Long id, Long userId);

    void joinActivity(Long activityId, Long userId);

    void cancelJoin(Long activityId, Long userId);
}
