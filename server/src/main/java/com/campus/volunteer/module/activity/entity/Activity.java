package com.campus.volunteer.module.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("cv_activity")
public class Activity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String coverImage;
    private String description;
    private String category;
    private String location;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer checkInRadius;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime signInStart;
    private LocalDateTime signInEnd;
    private LocalDateTime signOutEnd;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private BigDecimal hoursPerSession;
    private Integer status;
    private Long organizerId;
    private Integer requireAudit;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public Integer getCurrentParticipants() { return currentParticipants; }
    public void setCurrentParticipants(Integer currentParticipants) { this.currentParticipants = currentParticipants; }
    public BigDecimal getHoursPerSession() { return hoursPerSession; }
    public void setHoursPerSession(BigDecimal hoursPerSession) { this.hoursPerSession = hoursPerSession; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getOrganizerId() { return organizerId; }
    public void setOrganizerId(Long organizerId) { this.organizerId = organizerId; }
    public Integer getRequireAudit() { return requireAudit; }
    public void setRequireAudit(Integer requireAudit) { this.requireAudit = requireAudit; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}