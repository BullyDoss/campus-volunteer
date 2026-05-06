package com.campus.volunteer.module.enrollment.dto;

public class AuditDTO {
    private Integer status;
    private String remark;

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}