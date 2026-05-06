package com.campus.volunteer.module.statistics.service;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.volunteer.common.exception.BusinessException;
import com.campus.volunteer.common.constants.ErrorCode;
import com.campus.volunteer.module.activity.entity.Activity;
import com.campus.volunteer.module.activity.mapper.ActivityMapper;
import com.campus.volunteer.module.attendance.entity.Attendance;
import com.campus.volunteer.module.attendance.mapper.AttendanceMapper;
import com.campus.volunteer.module.enrollment.entity.Enrollment;
import com.campus.volunteer.module.enrollment.mapper.EnrollmentMapper;
import com.campus.volunteer.module.statistics.dto.HoursExportDTO;
import com.campus.volunteer.module.statistics.vo.DashboardVO;
import com.campus.volunteer.module.user.entity.User;
import com.campus.volunteer.module.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private final AttendanceMapper attendanceMapper;
    private final ActivityMapper activityMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final UserMapper userMapper;

    public StatisticsService(AttendanceMapper attendanceMapper, ActivityMapper activityMapper,
                              EnrollmentMapper enrollmentMapper, UserMapper userMapper) {
        this.attendanceMapper = attendanceMapper;
        this.activityMapper = activityMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.userMapper = userMapper;
    }

    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();

        long totalActivities = activityMapper.selectCount(
                new LambdaQueryWrapper<Activity>().eq(Activity::getStatus, 1)
        );
        vo.setTotalActivities((int) totalActivities);

        long totalStudents = userMapper.selectCount(null);
        vo.setTotalStudents((int) totalStudents);

        List<Attendance> allAttendances = attendanceMapper.selectList(
                new LambdaQueryWrapper<Attendance>().eq(Attendance::getStatus, 2)
        );
        double totalHours = allAttendances.stream()
                .mapToDouble(a -> a.getActualHours() != null ? a.getActualHours().doubleValue() : 0)
                .sum();
        vo.setTotalHours(java.math.BigDecimal.valueOf(totalHours));

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        long todayEnrollments = enrollmentMapper.selectCount(
                new LambdaQueryWrapper<Enrollment>()
                        .between(Enrollment::getCreateTime, todayStart, todayEnd)
        );
        vo.setTodayEnrollments((int) todayEnrollments);

        vo.setActivityTrend(getActivityTrend());
        vo.setCategoryStats(getCategoryStats());
        vo.setTopVolunteers(getTopVolunteers());

        return vo;
    }

    public void exportHours(HttpServletResponse response,
                            Long userId,
                            Long activityId,
                            LocalDate startDate,
                            LocalDate endDate) throws IOException {

        if (!StpUtil.hasRole("ADMIN")) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限导出");
        }

        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getStatus, 2);

        if (userId != null) {
            wrapper.eq(Attendance::getUserId, userId);
        }
        if (activityId != null) {
            wrapper.eq(Attendance::getActivityId, activityId);
        }
        if (startDate != null) {
            wrapper.ge(Attendance::getSignInTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(Attendance::getSignInTime, endDate.atTime(LocalTime.MAX));
        }

        List<Attendance> attendances = attendanceMapper.selectList(wrapper);
        List<HoursExportDTO> exportData = convertToExportData(attendances);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("志愿时长明细", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), HoursExportDTO.class)
                .sheet("志愿时长明细")
                .doWrite(exportData);
    }

    private List<Map<String, Object>> getActivityTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            long count = activityMapper.selectCount(
                    new LambdaQueryWrapper<Activity>()
                            .eq(Activity::getStatus, 1)
                            .ge(Activity::getCreateTime, start)
                            .le(Activity::getCreateTime, end)
            );

            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("count", count);
            trend.add(item);
        }
        return trend;
    }

    private List<Map<String, Object>> getCategoryStats() {
        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>().isNotNull(Activity::getCategory)
        );

        return activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", entry.getKey());
                    item.put("value", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> getTopVolunteers() {
        List<Attendance> attendances = attendanceMapper.selectList(
                new LambdaQueryWrapper<Attendance>().eq(Attendance::getStatus, 2)
        );

        return attendances.stream()
                .collect(Collectors.groupingBy(Attendance::getUserId,
                        Collectors.summingDouble(a -> a.getActualHours() != null ?
                                a.getActualHours().doubleValue() : 0)))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10)
                .map(entry -> {
                    User user = userMapper.selectById(entry.getKey());
                    Map<String, Object> item = new HashMap<>();
                    item.put("userId", entry.getKey());
                    item.put("userName", user != null ? user.getRealName() : "未知");
                    item.put("hours", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    private List<HoursExportDTO> convertToExportData(List<Attendance> attendances) {
        return attendances.stream().map(att -> {
            HoursExportDTO dto = new HoursExportDTO();

            User user = userMapper.selectById(att.getUserId());
            if (user != null) {
                dto.setStudentId(user.getStudentId());
                dto.setRealName(user.getRealName());
            }

            Activity activity = activityMapper.selectById(att.getActivityId());
            if (activity != null) {
                dto.setActivityTitle(activity.getTitle());
                dto.setCategory(activity.getCategory());
            }

            dto.setSignInTime(att.getSignInTime());
            dto.setSignOutTime(att.getSignOutTime());
            dto.setActualHours(att.getActualHours());

            switch (att.getStatus()) {
                case 0: dto.setStatusText("未签到"); break;
                case 1: dto.setStatusText("已签到"); break;
                case 2: dto.setStatusText("已签退"); break;
                default: dto.setStatusText("未知");
            }

            return dto;
        }).collect(Collectors.toList());
    }
}