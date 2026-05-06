package com.campus.volunteer.module.statistics.vo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardVO {
    private Integer totalActivities;
    private Integer totalStudents;
    private BigDecimal totalHours;
    private Integer todayEnrollments;

    private List<Map<String, Object>> activityTrend;
    private List<Map<String, Object>> categoryStats;
    private List<Map<String, Object>> topVolunteers;

    public Integer getTotalActivities() { return totalActivities; }
    public void setTotalActivities(Integer totalActivities) { this.totalActivities = totalActivities; }
    public Integer getTotalStudents() { return totalStudents; }
    public void setTotalStudents(Integer totalStudents) { this.totalStudents = totalStudents; }
    public BigDecimal getTotalHours() { return totalHours; }
    public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }
    public Integer getTodayEnrollments() { return todayEnrollments; }
    public void setTodayEnrollments(Integer todayEnrollments) { this.todayEnrollments = todayEnrollments; }
    public List<Map<String, Object>> getActivityTrend() { return activityTrend; }
    public void setActivityTrend(List<Map<String, Object>> activityTrend) { this.activityTrend = activityTrend; }
    public List<Map<String, Object>> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(List<Map<String, Object>> categoryStats) { this.categoryStats = categoryStats; }
    public List<Map<String, Object>> getTopVolunteers() { return topVolunteers; }
    public void setTopVolunteers(List<Map<String, Object>> topVolunteers) { this.topVolunteers = topVolunteers; }
}