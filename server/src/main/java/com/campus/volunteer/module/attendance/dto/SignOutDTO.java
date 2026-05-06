package com.campus.volunteer.module.attendance.dto;

import java.math.BigDecimal;

public class SignOutDTO {
    private Long activityId;
    private BigDecimal latitude;
    private BigDecimal longitude;

    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
}