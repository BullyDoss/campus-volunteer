package com.campus.volunteer.module.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("cv_attendance")
public class Attendance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long enrollmentId;
    private Long activityId;
    private Long userId;
    private LocalDateTime signInTime;
    private String signInQrCode;
    private BigDecimal signInLatitude;
    private BigDecimal signInLongitude;
    private LocalDateTime signOutTime;
    private BigDecimal signOutLatitude;
    private BigDecimal signOutLongitude;
    private BigDecimal actualHours;
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Long enrollmentId) { this.enrollmentId = enrollmentId; }
    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDateTime getSignInTime() { return signInTime; }
    public void setSignInTime(LocalDateTime signInTime) { this.signInTime = signInTime; }
    public String getSignInQrCode() { return signInQrCode; }
    public void setSignInQrCode(String signInQrCode) { this.signInQrCode = signInQrCode; }
    public BigDecimal getSignInLatitude() { return signInLatitude; }
    public void setSignInLatitude(BigDecimal signInLatitude) { this.signInLatitude = signInLatitude; }
    public BigDecimal getSignInLongitude() { return signInLongitude; }
    public void setSignInLongitude(BigDecimal signInLongitude) { this.signInLongitude = signInLongitude; }
    public LocalDateTime getSignOutTime() { return signOutTime; }
    public void setSignOutTime(LocalDateTime signOutTime) { this.signOutTime = signOutTime; }
    public BigDecimal getSignOutLatitude() { return signOutLatitude; }
    public void setSignOutLatitude(BigDecimal signOutLatitude) { this.signOutLatitude = signOutLatitude; }
    public BigDecimal getSignOutLongitude() { return signOutLongitude; }
    public void setSignOutLongitude(BigDecimal signOutLongitude) { this.signOutLongitude = signOutLongitude; }
    public BigDecimal getActualHours() { return actualHours; }
    public void setActualHours(BigDecimal actualHours) { this.actualHours = actualHours; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}