package com.campus.volunteer.module.enrollment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.volunteer.common.Result;
import com.campus.volunteer.module.enrollment.dto.AuditDTO;
import com.campus.volunteer.module.enrollment.service.EnrollmentService;
import com.campus.volunteer.module.enrollment.vo.EnrollmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "报名管理")
@RestController
@RequestMapping("/enrollment")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @Operation(summary = "我的报名列表")
    @GetMapping("/my")
    public Result<Page<EnrollmentVO>> myEnrollments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.ok(enrollmentService.getMyEnrollments(pageNum, pageSize, status));
    }

    @Operation(summary = "报名活动")
    @PostMapping("/{activityId}")
    public Result<Void> enroll(@PathVariable Long activityId) {
        enrollmentService.enroll(activityId);
        return Result.ok("报名成功", null);
    }

    @Operation(summary = "取消报名")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        enrollmentService.cancelEnrollment(id);
        return Result.ok("取消成功", null);
    }

    @Operation(summary = "审核报名")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody AuditDTO dto) {
        enrollmentService.audit(id, dto.getStatus(), dto.getRemark());
        return Result.ok("审核完成", null);
    }
}