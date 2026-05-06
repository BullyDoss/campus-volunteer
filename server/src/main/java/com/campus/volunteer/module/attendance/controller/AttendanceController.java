package com.campus.volunteer.module.attendance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.volunteer.common.Result;
import com.campus.volunteer.module.attendance.dto.SignInDTO;
import com.campus.volunteer.module.attendance.dto.SignOutDTO;
import com.campus.volunteer.module.attendance.service.AttendanceService;
import com.campus.volunteer.module.attendance.vo.AttendanceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@Tag(name = "签到管理")
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @Operation(summary = "我的签到记录")
    @GetMapping("/my")
    public Result<Page<AttendanceVO>> myAttendances(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(attendanceService.getMyAttendances(pageNum, pageSize));
    }

    @Operation(summary = "生成签到二维码")
    @GetMapping("/qrcode/{activityId}")
    public Result<String> generateQrCode(@PathVariable Long activityId) {
        return Result.ok(attendanceService.generateQrCode(activityId));
    }

    @Operation(summary = "签到")
    @PostMapping("/signin")
    public Result<Void> signIn(@Valid @RequestBody SignInDTO dto) {
        attendanceService.signIn(dto);
        return Result.ok("签到成功", null);
    }

    @Operation(summary = "签退")
    @PostMapping("/signout")
    public Result<Void> signOut(@Valid @RequestBody SignOutDTO dto) {
        attendanceService.signOut(dto);
        return Result.ok("签退成功", null);
    }
}