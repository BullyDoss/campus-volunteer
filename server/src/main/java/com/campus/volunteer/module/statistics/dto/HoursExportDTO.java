package com.campus.volunteer.module.statistics.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HoursExportDTO {
    @ExcelProperty("学号")
    private String studentId;

    @ExcelProperty("姓名")
    private String realName;

    @ExcelProperty("活动名称")
    private String activityTitle;

    @ExcelProperty("活动分类")
    private String category;

    @ExcelProperty("签到时间")
    private LocalDateTime signInTime;

    @ExcelProperty("签退时间")
    private LocalDateTime signOutTime;

    @ExcelProperty("实际时长(小时)")
    private BigDecimal actualHours;

    @ExcelProperty("状态")
    private String statusText;

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getActivityTitle() { return activityTitle; }
    public void setActivityTitle(String activityTitle) { this.activityTitle = activityTitle; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDateTime getSignInTime() { return signInTime; }
    public void setSignInTime(LocalDateTime signInTime) { this.signInTime = signInTime; }
    public LocalDateTime getSignOutTime() { return signOutTime; }
    public void setSignOutTime(LocalDateTime signOutTime) { this.signOutTime = signOutTime; }
    public BigDecimal getActualHours() { return actualHours; }
    public void setActualHours(BigDecimal actualHours) { this.actualHours = actualHours; }
    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }
}