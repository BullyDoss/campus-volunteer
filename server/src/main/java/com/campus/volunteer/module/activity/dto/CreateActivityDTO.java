package com.campus.volunteer.module.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CreateActivityDTO {
    @NotBlank(message = "活动标题不能为空")
    private String title;
    private String coverImage;
    private String description;
    private String category;
    @NotBlank(message = "活动地点不能为空")
    private String location;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer checkInRadius;
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    @NotNull(message = "签到开始时间不能为空")
    private LocalDateTime signInStart;
    @NotNull(message = "签到结束时间不能为空")
    private LocalDateTime signInEnd;
    private LocalDateTime signOutEnd;
    @NotNull(message = "最大参与人数不能为空")
    private Integer maxParticipants;
    private BigDecimal hoursPerSession;
    private Boolean requireAudit;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public Integer getCheckInRadius() { return checkInRadius; }
    public void setCheckInRadius(Integer checkInRadius) { this.checkInRadius = checkInRadius; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public LocalDateTime getSignInStart() { return signInStart; }
    public void setSignInStart(LocalDateTime signInStart) { this.signInStart = signInStart; }
    public LocalDateTime getSignInEnd() { return signInEnd; }
    public void setSignInEnd(LocalDateTime signInEnd) { this.signInEnd = signInEnd; }
    public LocalDateTime getSignOutEnd() { return signOutEnd; }
    public void setSignOutEnd(LocalDateTime signOutEnd) { this.signOutEnd = signOutEnd; }
    public Integer getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(Integer maxParticipants) { this.maxParticipants = maxParticipants; }
    public BigDecimal getHoursPerSession() { return hoursPerSession; }
    public void setHoursPerSession(BigDecimal hoursPerSession) { this.hoursPerSession = hoursPerSession; }
    public Boolean getRequireAudit() { return requireAudit; }
    public void setRequireAudit(Boolean requireAudit) { this.requireAudit = requireAudit; }
}