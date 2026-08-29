package com.zhiqusocial.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhiqusocial.entity.Activity;
import com.zhiqusocial.entity.ActivityParticipant;
import com.zhiqusocial.entity.User;
import com.zhiqusocial.mapper.ActivityMapper;
import com.zhiqusocial.mapper.ActivityParticipantMapper;
import com.zhiqusocial.mapper.UserMapper;
import com.zhiqusocial.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    private final UserMapper userMapper;
    private final ActivityParticipantMapper participantMapper;

    @Override
    public Activity createActivity(Long userId, Activity activity) {
        activity.setUserId(userId);
        activity.setCurrentParticipants(0);
        // 新活动默认待审核，管理员通过后变为进行中
        activity.setStatus(0);
        baseMapper.insert(activity);
        return activity;
    }

    @Override
    public Page<Activity> getActivityList(Integer pageNum, Integer pageSize, String city, String keyword) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(city)) {
            wrapper.like(Activity::getCity, city.trim());
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            // 嵌套保证 OR 条件整体作为一组，避免与其他条件串扰
            wrapper.and(w -> w
                    .like(Activity::getTitle, kw)
                    .or()
                    .like(Activity::getDescription, kw)
                    .or()
                    .like(Activity::getAddress, kw)
                    .or()
                    .like(Activity::getCity, kw));
        }
        // 前台列表默认只展示进行中/已结束，待审核对普通用户隐藏
        wrapper.in(Activity::getStatus, 1, 2);
        wrapper.orderByDesc(Activity::getCreateTime);

        Page<Activity> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(this::fillOrganizer);
        return page;
    }

    @Override
    public Activity getActivityDetail(Long id, Long userId) {
        Activity activity = baseMapper.selectById(id);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        fillOrganizer(activity);
        activity.setJoined(isJoined(id, userId));
        return activity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void joinActivity(Long activityId, Long userId) {
        Activity activity = baseMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        if (activity.getStatus() == null || activity.getStatus() != 1) {
            if (activity.getStatus() != null && activity.getStatus() == 0) {
                throw new RuntimeException("活动尚未通过审核");
            }
            throw new RuntimeException("活动已结束或已取消");
        }
        if (activity.getMaxParticipants() != null
                && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动已满员");
        }

        ActivityParticipant existing = participantMapper.selectOne(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getUserId, userId));

        if (existing != null) {
            if (existing.getStatus() != null && existing.getStatus() == 1) {
                throw new RuntimeException("您已报名该活动");
            }
            // 曾取消，重新报名
            existing.setStatus(1);
            existing.setUpdateTime(LocalDateTime.now());
            participantMapper.updateById(existing);
        } else {
            ActivityParticipant participant = new ActivityParticipant();
            participant.setActivityId(activityId);
            participant.setUserId(userId);
            participant.setStatus(1);
            participant.setCreateTime(LocalDateTime.now());
            participant.setUpdateTime(LocalDateTime.now());
            try {
                participantMapper.insert(participant);
            } catch (DuplicateKeyException e) {
                throw new RuntimeException("您已报名该活动");
            }
        }

        baseMapper.update(null, new LambdaUpdateWrapper<Activity>()
                .eq(Activity::getId, activityId)
                .setSql("current_participants = current_participants + 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelJoin(Long activityId, Long userId) {
        ActivityParticipant existing = participantMapper.selectOne(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getUserId, userId)
                .eq(ActivityParticipant::getStatus, 1));
        if (existing == null) {
            throw new RuntimeException("您尚未报名该活动");
        }

        int updated = participantMapper.update(null, new LambdaUpdateWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getId, existing.getId())
                .eq(ActivityParticipant::getStatus, 1)
                .set(ActivityParticipant::getStatus, 0)
                .set(ActivityParticipant::getUpdateTime, LocalDateTime.now()));
        if (updated == 0) {
            throw new RuntimeException("取消报名失败，请刷新后重试");
        }

        baseMapper.update(null, new LambdaUpdateWrapper<Activity>()
                .eq(Activity::getId, activityId)
                .setSql("current_participants = GREATEST(IFNULL(current_participants, 0) - 1, 0)"));
    }

    private boolean isJoined(Long activityId, Long userId) {
        if (userId == null || activityId == null) {
            return false;
        }
        Long count = participantMapper.selectCount(new LambdaQueryWrapper<ActivityParticipant>()
                .eq(ActivityParticipant::getActivityId, activityId)
                .eq(ActivityParticipant::getUserId, userId)
                .eq(ActivityParticipant::getStatus, 1));
        return count != null && count > 0;
    }

    private void fillOrganizer(Activity activity) {
        User user = userMapper.selectById(activity.getUserId());
        if (user != null) {
            activity.setOrganizerName(user.getNickname());
        }
    }
}
