package com.campus.volunteer.module.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.volunteer.common.Result;
import com.campus.volunteer.module.activity.dto.CreateActivityDTO;
import com.campus.volunteer.module.activity.service.ActivityService;
import com.campus.volunteer.module.activity.vo.ActivityVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@Tag(name = "活动管理")
@RestController
@RequestMapping("/activity")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @Operation(summary = "获取活动列表")
    @GetMapping("/list")
    public Result<Page<ActivityVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.ok(activityService.getActivityList(pageNum, pageSize, keyword, status));
    }

    @Operation(summary = "获取活动详情")
    @GetMapping("/{id}")
    public Result<ActivityVO> detail(@PathVariable Long id) {
        return Result.ok(activityService.getActivityDetail(id));
    }

    @Operation(summary = "创建活动")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CreateActivityDTO dto) {
        return Result.ok("创建成功", activityService.createActivity(dto));
    }

    @Operation(summary = "发布活动")
    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        activityService.publishActivity(id);
        return Result.ok("发布成功", null);
    }
}