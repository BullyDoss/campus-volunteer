package com.campus.volunteer.module.activity.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.volunteer.common.constants.ErrorCode;
import com.campus.volunteer.common.exception.BusinessException;
import com.campus.volunteer.module.activity.dto.CreateActivityDTO;
import com.campus.volunteer.module.activity.entity.Activity;
import com.campus.volunteer.module.activity.mapper.ActivityMapper;
import com.campus.volunteer.module.activity.vo.ActivityVO;
import com.campus.volunteer.module.user.entity.User;
import com.campus.volunteer.module.user.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;

    public ActivityService(ActivityMapper activityMapper, UserMapper userMapper) {
        this.activityMapper = activityMapper;
        this.userMapper = userMapper;
    }

    public Page<ActivityVO> getActivityList(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Activity::getTitle, keyword).or().like(Activity::getCategory, keyword);
        }
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        wrapper.orderByDesc(Activity::getCreateTime);

        Page<Activity> result = activityMapper.selectPage(page, wrapper);
        return convertToVOPage(result);
    }

    public ActivityVO getActivityDetail(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_NOT_FOUND, "活动不存在");
        }
        return convertToVO(activity);
    }

    @Transactional
    public Long createActivity(CreateActivityDTO dto) {
        if (!StpUtil.hasRole("ORGANIZER") && !StpUtil.hasRole("ADMIN")) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限发布活动");
        }

        Activity activity = new Activity();
        BeanUtils.copyProperties(dto, activity);

        Object loginId = StpUtil.getLoginId();
        activity.setOrganizerId(Long.valueOf(loginId.toString()));
        activity.setStatus(0);
        activity.setCurrentParticipants(0);
        activity.setRequireAudit(dto.getRequireAudit() != null ? (dto.getRequireAudit() ? 1 : 0) : 0);

        if (activity.getHoursPerSession() == null) {
            activity.setHoursPerSession(new java.math.BigDecimal("2.00"));
        }
        if (activity.getCheckInRadius() == null) {
            activity.setCheckInRadius(100);
        }

        activityMapper.insert(activity);
        return activity.getId();
    }

    @Transactional
    public void publishActivity(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_NOT_FOUND, "活动不存在");
        }

        Object loginId = StpUtil.getLoginId();
        if (!activity.getOrganizerId().equals(Long.valueOf(loginId.toString())) && !StpUtil.hasRole("ADMIN")) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作");
        }

        activity.setStatus(1);
        activityMapper.updateById(activity);
    }

    private Page<ActivityVO> convertToVOPage(Page<Activity> page) {
        Page<ActivityVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<ActivityVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(records);
        return voPage;
    }

    private ActivityVO convertToVO(Activity activity) {
        ActivityVO vo = new ActivityVO();
        BeanUtils.copyProperties(activity, vo);
        vo.setRequireAudit(activity.getRequireAudit() == 1);

        User organizer = userMapper.selectById(activity.getOrganizerId());
        if (organizer != null) {
            vo.setOrganizerName(organizer.getRealName());
        }
        return vo;
    }
}