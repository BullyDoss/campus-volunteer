package com.campus.volunteer.module.attendance.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.volunteer.common.constants.ErrorCode;
import com.campus.volunteer.common.exception.BusinessException;
import com.campus.volunteer.module.activity.entity.Activity;
import com.campus.volunteer.module.activity.mapper.ActivityMapper;
import com.campus.volunteer.module.attendance.dto.SignInDTO;
import com.campus.volunteer.module.attendance.dto.SignOutDTO;
import com.campus.volunteer.module.attendance.entity.Attendance;
import com.campus.volunteer.module.attendance.mapper.AttendanceMapper;
import com.campus.volunteer.module.attendance.vo.AttendanceVO;
import com.campus.volunteer.module.enrollment.entity.Enrollment;
import com.campus.volunteer.module.enrollment.mapper.EnrollmentMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);

    private final AttendanceMapper attendanceMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final ActivityMapper activityMapper;
    private final StringRedisTemplate redisTemplate;

    public AttendanceService(AttendanceMapper attendanceMapper, EnrollmentMapper enrollmentMapper,
                              ActivityMapper activityMapper, StringRedisTemplate redisTemplate) {
        this.attendanceMapper = attendanceMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.activityMapper = activityMapper;
        this.redisTemplate = redisTemplate;
    }

    public Page<AttendanceVO> getMyAttendances(Integer pageNum, Integer pageSize) {
        Object loginId = StpUtil.getLoginId();
        Page<Attendance> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getUserId, Long.valueOf(loginId.toString()));
        wrapper.orderByDesc(Attendance::getCreateTime);

        Page<Attendance> result = attendanceMapper.selectPage(page, wrapper);
        return convertToVOPage(result);
    }

    public String generateQrCode(Long activityId) {
        if (!StpUtil.hasRole("ORGANIZER") && !StpUtil.hasRole("ADMIN")) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限生成二维码");
        }

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_NOT_FOUND, "活动不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getSignInStart()) || now.isAfter(activity.getSignInEnd())) {
            throw new BusinessException("当前不在签到时间范围内");
        }

        String qrCode = IdUtil.fastSimpleUUID();
        String redisKey = "qr:activity:" + activityId + ":" + qrCode;
        redisTemplate.opsForValue().set(redisKey, "valid", 5, TimeUnit.MINUTES);
        
        log.info("活动 {} 生成签到二维码: {}", activityId, qrCode);
        return qrCode;
    }

    @Transactional
    public void signIn(SignInDTO dto) {
        Object loginId = StpUtil.getLoginId();
        Long userId = Long.valueOf(loginId.toString());

        Activity activity = activityMapper.selectById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_NOT_FOUND, "活动不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getSignInStart())) {
            throw new BusinessException(ErrorCode.Attendance.SIGN_IN_TIME_INVALID, "签到尚未开始");
        }
        if (now.isAfter(activity.getSignInEnd())) {
            throw new BusinessException(ErrorCode.Attendance.SIGN_IN_TIME_INVALID, "签到已结束");
        }

        if (StrUtil.isBlank(dto.getQrCode())) {
            throw new BusinessException("二维码不能为空");
        }

        String redisKey = "qr:activity:" + dto.getActivityId() + ":" + dto.getQrCode();
        String isValid = redisTemplate.opsForValue().getAndDelete(redisKey);
        if (!"valid".equals(isValid)) {
            throw new BusinessException("二维码无效或已过期");
        }

        LambdaQueryWrapper<Enrollment> enrollWrapper = new LambdaQueryWrapper<>();
        enrollWrapper.eq(Enrollment::getActivityId, dto.getActivityId())
                     .eq(Enrollment::getUserId, userId)
                     .in(Enrollment::getStatus, 0, 1);
        Enrollment enrollment = enrollmentMapper.selectOne(enrollWrapper);
        if (enrollment == null) {
            throw new BusinessException(ErrorCode.Activity.NOT_ENROLLED, "未报名该活动或报名未通过");
        }

        Attendance existing = attendanceMapper.selectOne(
                new LambdaQueryWrapper<Attendance>()
                        .eq(Attendance::getActivityId, dto.getActivityId())
                        .eq(Attendance::getUserId, userId)
        );
        if (existing != null && existing.getStatus() >= 1) {
            throw new BusinessException(ErrorCode.Attendance.ALREADY_SIGNED_IN, "已签到，请勿重复签到");
        }

        if (dto.getLatitude() != null && dto.getLongitude() != null && 
            activity.getLatitude() != null && activity.getLongitude() != null) {
            double distance = calculateDistance(
                    activity.getLatitude().doubleValue(), activity.getLongitude().doubleValue(),
                    dto.getLatitude().doubleValue(), dto.getLongitude().doubleValue()
            );
            int radius = activity.getCheckInRadius() != null ? activity.getCheckInRadius() : 100;
            if (distance > radius) {
                throw new BusinessException(ErrorCode.Attendance.LOCATION_OUT_OF_RANGE, 
                        "当前位置距离活动地点超过" + radius + "米，无法签到");
            }
        }

        Attendance attendance = new Attendance();
        attendance.setEnrollmentId(enrollment.getId());
        attendance.setActivityId(dto.getActivityId());
        attendance.setUserId(userId);
        attendance.setSignInTime(now);
        attendance.setSignInQrCode(dto.getQrCode());
        attendance.setSignInLatitude(dto.getLatitude());
        attendance.setSignInLongitude(dto.getLongitude());
        attendance.setStatus(1);
        attendanceMapper.insert(attendance);

        log.info("用户 {} 签到活动 {} 成功", userId, dto.getActivityId());
    }

    @Transactional
    public void signOut(SignOutDTO dto) {
        Object loginId = StpUtil.getLoginId();
        Long userId = Long.valueOf(loginId.toString());

        Activity activity = activityMapper.selectById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException(ErrorCode.Activity.ACTIVITY_NOT_FOUND, "活动不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (activity.getSignOutEnd() != null && now.isAfter(activity.getSignOutEnd())) {
            throw new BusinessException("签退时间已截止");
        }

        Attendance attendance = attendanceMapper.selectOne(
                new LambdaQueryWrapper<Attendance>()
                        .eq(Attendance::getActivityId, dto.getActivityId())
                        .eq(Attendance::getUserId, userId)
        );

        if (attendance == null || attendance.getStatus() < 1) {
            throw new BusinessException(ErrorCode.Attendance.NOT_SIGN_IN_YET, "请先签到");
        }

        if (attendance.getStatus() == 2) {
            throw new BusinessException(ErrorCode.Attendance.ALREADY_SIGNED_OUT, "已签退，请勿重复签退");
        }

        if (dto.getLatitude() != null && dto.getLongitude() != null &&
            activity.getLatitude() != null && activity.getLongitude() != null) {
            double distance = calculateDistance(
                    activity.getLatitude().doubleValue(), activity.getLongitude().doubleValue(),
                    dto.getLatitude().doubleValue(), dto.getLongitude().doubleValue()
            );
            int radius = activity.getCheckInRadius() != null ? activity.getCheckInRadius() : 100;
            if (distance > radius * 2) {
                throw new BusinessException(ErrorCode.Attendance.LOCATION_OUT_OF_RANGE,
                        "当前位置距离活动地点较远，请确认是否在活动现场");
            }
        }

        long minutes = ChronoUnit.MINUTES.between(attendance.getSignInTime(), now);
        BigDecimal actualHours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, 
                java.math.RoundingMode.HALF_UP);

        attendance.setSignOutTime(now);
        attendance.setSignOutLatitude(dto.getLatitude());
        attendance.setSignOutLongitude(dto.getLongitude());
        attendance.setActualHours(actualHours);
        attendance.setStatus(2);
        attendanceMapper.updateById(attendance);

        updateVolunteerHours(userId, actualHours);

        log.info("用户 {} 签退活动 {} 成功，时长: {} 小时", userId, dto.getActivityId(), actualHours);
    }

    private void updateVolunteerHours(Long userId, BigDecimal hours) {
        // TODO: 更新志愿时长汇总表
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    private Page<AttendanceVO> convertToVOPage(Page<Attendance> page) {
        Page<AttendanceVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<AttendanceVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(records);
        return voPage;
    }

    private AttendanceVO convertToVO(Attendance attendance) {
        AttendanceVO vo = new AttendanceVO();
        BeanUtils.copyProperties(attendance, vo);

        Activity activity = activityMapper.selectById(attendance.getActivityId());
        if (activity != null) {
            vo.setActivityTitle(activity.getTitle());
        }
        return vo;
    }
}