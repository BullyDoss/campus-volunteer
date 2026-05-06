package com.campus.volunteer.module.statistics.controller;

import com.campus.volunteer.common.Result;
import com.campus.volunteer.module.statistics.service.StatisticsService;
import com.campus.volunteer.module.statistics.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

@Tag(name = "统计管理")
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @Operation(summary = "获取仪表盘数据")
    @GetMapping("/dashboard")
    public Result<DashboardVO> dashboard() {
        return Result.ok(statisticsService.getDashboard());
    }

    @Operation(summary = "导出志愿时长明细")
    @GetMapping("/export/hours")
    public void exportHours(HttpServletResponse response,
                           @RequestParam(required = false) Long userId,
                           @RequestParam(required = false) Long activityId,
                           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                           @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) throws IOException {
        statisticsService.exportHours(response, userId, activityId, startDate, endDate);
    }
}