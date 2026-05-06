package com.campus.volunteer.module.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.volunteer.module.enrollment.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {
}