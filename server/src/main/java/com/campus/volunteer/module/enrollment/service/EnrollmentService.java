package com.campus.volunteer.module.enrollment.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.volunteer.common.constants.ErrorCode;
import com.campus.volunteer.common.exception.BusinessException;
import com.campus.volunteer.module.activity.entity.Activity;
import com.campus.volunteer.module.activity.mapper.ActivityMapper;
import com.campus.volunteer.module.enrollment.entity.Enrollment;
import com.campus.volunteer.module.enrollment.mapper.EnrollmentMapper;
import com.campus.volunteer.module.enrollment.vo.EnrollmentVO;
import com.campus.volunteer.module.user.entity.User;
import com.campus.volunteer.module.user.mapper.UserMapper;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentService.class);

    private final EnrollmentMapper enrollmentMapper;
    private final ActivityMapper activityMapper;
    private final RedissonClient redissonClient;
    private final UserMapper userMapper;

    public EnrollmentService(EnrollmentMapper enrollmentMapper, ActivityMapper activityMapper,
                             RedissonClient redissonClient, UserMapper userMapper) {
        this.enrollmentMapper = enrollmentMapper;
        this.activityMapper = activityMapper;
        this.redissonClient = redissonClient;
        this.userMapper = userMapper;
    }

    public Page<EnrollmentVO> getMyEnrollments(Integer pageNum, Integer pageSize, Integer status) {
        Object loginId = StpUtil.getLoginId();
        Page<Enrollment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getUserId, Long.valueOf(loginId.toString()));
        if (status != null) {
            wrapper.eq(Enrollment::getStatus, status);
        }
        wrapper.orderByDesc(Enrollment::getCreateTime);

        Page<Enrollment> result = enrollmentMapper.selectPage(page, wrapper);
        return convertToVOPage(result);
    }

    @Transactional
    public void enroll(Long activityId) {
        Object loginId = StpUtil.getLoginId();
        Long userId = Long.valueOf(loginId.toString());

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || activity.getDeleted() == 1) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_NOT_FOUND, "活动不存在");
        }

        if (activity.getStatus() != 1) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_ENDED, "活动未发布或已结束");
        }

        if (activity.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_ENDED, "活动已开始，无法报名");
        }

        Long existingCount = enrollmentMapper.selectCount(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getActivityId, activityId)
                        .eq(Enrollment::getUserId, userId)
        );
        if (existingCount > 0) {
            throw new BusinessException(ErrorCode.Activity.ENROLLMENT_EXISTS, "已报名该活动");
        }

        String lockKey = "activity:enroll:" + activityId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean locked = lock.tryLock(5, 10, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("系统繁忙，请稍后重试");
            }

            Activity freshActivity = activityMapper.selectById(activityId);

            if (freshActivity.getMaxParticipants() > 0 &&
                freshActivity.getCurrentParticipants() >= freshActivity.getMaxParticipants()) {
                throw new BusinessException(ErrorCode.Activity.ACTIVITY_FULL, "活动名额已满");
            }

            Enrollment enrollment = new Enrollment();
            enrollment.setActivityId(activityId);
            enrollment.setUserId(userId);
            enrollment.setStatus(freshActivity.getRequireAudit() == 1 ? 0 : 1);
            enrollmentMapper.insert(enrollment);

            freshActivity.setCurrentParticipants(freshActivity.getCurrentParticipants() + 1);
            activityMapper.updateById(freshActivity);

            log.info("用户 {} 报名活动 {} 成功", userId, activityId);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("报名异常", e);
            throw new BusinessException("报名失败，请稍后重试");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional
    public void cancelEnrollment(Long enrollmentId) {
        Object loginId = StpUtil.getLoginId();
        Long userId = Long.valueOf(loginId.toString());

        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ErrorCode.Activity.NOT_ENROLLED, "报名记录不存在");
        }

        if (!enrollment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作");
        }

        if (enrollment.getStatus() != 0 && enrollment.getStatus() != 1) {
            throw new BusinessException("当前状态无法取消");
        }

        Activity activity = activityMapper.selectById(enrollment.getActivityId());
        if (activity != null && activity.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("活动已开始，无法取消报名");
        }

        enrollment.setStatus(3);
        enrollment.setCancelReason("用户主动取消");
        enrollmentMapper.updateById(enrollment);

        if (activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activityMapper.updateById(activity);
        }
    }

    @Transactional
    public void audit(Long enrollmentId, Integer status, String remark) {
        if (!StpUtil.hasRole("ADMIN") && !StpUtil.hasRole("ORGANIZER")) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限审核");
        }

        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(ErrorCode.Activity.NOT_ENROLLED, "报名记录不存在");
        }

        if (enrollment.getStatus() != 0) {
            throw new BusinessException("该记录无需审核");
        }

        Object loginId = StpUtil.getLoginId();
        enrollment.setStatus(status);
        enrollment.setAuditRemark(remark);
        enrollment.setAuditUserId(Long.valueOf(loginId.toString()));
        enrollment.setAuditTime(LocalDateTime.now());
        enrollmentMapper.updateById(enrollment);

        if (status == 2) {
            Activity activity = activityMapper.selectById(enrollment.getActivityId());
            if (activity != null && activity.getCurrentParticipants() > 0) {
                activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
                activityMapper.updateById(activity);
            }
        }
    }

    private Page<EnrollmentVO> convertToVOPage(Page<Enrollment> page) {
        Page<EnrollmentVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<EnrollmentVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(records);
        return voPage;
    }

    private EnrollmentVO convertToVO(Enrollment enrollment) {
        EnrollmentVO vo = new EnrollmentVO();
        BeanUtils.copyProperties(enrollment, vo);

        Activity activity = activityMapper.selectById(enrollment.getActivityId());
        if (activity != null) {
            vo.setActivityTitle(activity.getTitle());
        }

        User user = userMapper.selectById(enrollment.getUserId());
        if (user != null) {
            vo.setUserName(user.getRealName());
        }

        return vo;
    }
}