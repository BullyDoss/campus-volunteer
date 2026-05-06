-- 校园志愿时长管理系统数据库初始化脚本
-- 数据库: campus_volunteer
-- 字符集: utf8mb4

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `cv_user`;
CREATE TABLE `cv_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `student_id` varchar(20) DEFAULT NULL COMMENT '学号/工号',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint DEFAULT 0 COMMENT '性别: 0未知 1男 2女',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1正常',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删 1已删',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 角色表
-- ----------------------------
DROP TABLE IF EXISTS `cv_role`;
CREATE TABLE `cv_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(255) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1正常',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删 1已删',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `cv_user_role`;
CREATE TABLE `cv_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ----------------------------
-- 活动表
-- ----------------------------
DROP TABLE IF EXISTS `cv_activity`;
CREATE TABLE `cv_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `title` varchar(200) NOT NULL COMMENT '活动标题',
  `cover_image` varchar(500) DEFAULT NULL COMMENT '封面图',
  `description` text COMMENT '活动描述',
  `category` varchar(50) DEFAULT NULL COMMENT '活动分类',
  `location` varchar(200) DEFAULT NULL COMMENT '活动地点',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `check_in_radius` int DEFAULT 100 COMMENT '签到半径(米)',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `sign_in_start` datetime NOT NULL COMMENT '签到开始时间',
  `sign_in_end` datetime NOT NULL COMMENT '签到结束时间',
  `sign_out_end` datetime DEFAULT NULL COMMENT '签退截止时间',
  `max_participants` int NOT NULL DEFAULT 0 COMMENT '最大参与人数(0不限)',
  `current_participants` int NOT NULL DEFAULT 0 COMMENT '当前报名人数',
  `hours_per_session` decimal(4,2) DEFAULT 2.00 COMMENT '每次活动时长(小时)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0草稿 1已发布 2进行中 3已结束 4已取消',
  `organizer_id` bigint NOT NULL COMMENT '组织者ID',
  `require_audit` tinyint NOT NULL DEFAULT 0 COMMENT '是否需要审核: 0否 1是',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删 1已删',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_organizer_id` (`organizer_id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';

-- ----------------------------
-- 报名记录表
-- ----------------------------
DROP TABLE IF EXISTS `cv_enrollment`;
CREATE TABLE `cv_enrollment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` bigint NOT NULL COMMENT '活动ID',
  `user_id` bigint NOT NULL COMMENT '学生用户ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0待审核 1已通过 2已拒绝 3已取消',
  `audit_remark` varchar(255) DEFAULT NULL COMMENT '审核备注',
  `audit_user_id` bigint DEFAULT NULL COMMENT '审核人ID',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删 1已删',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报名记录表';

-- ----------------------------
-- 签到签退记录表
-- ----------------------------
DROP TABLE IF EXISTS `cv_attendance`;
CREATE TABLE `cv_attendance` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `enrollment_id` bigint NOT NULL COMMENT '报名记录ID',
  `activity_id` bigint NOT NULL COMMENT '活动ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `sign_in_time` datetime DEFAULT NULL COMMENT '签到时间',
  `sign_in_qr_code` varchar(64) DEFAULT NULL COMMENT '签到二维码标识',
  `sign_in_latitude` decimal(10,6) DEFAULT NULL COMMENT '签到纬度',
  `sign_in_longitude` decimal(10,6) DEFAULT NULL COMMENT '签到经度',
  `sign_out_time` datetime DEFAULT NULL COMMENT '签退时间',
  `sign_out_latitude` decimal(10,6) DEFAULT NULL COMMENT '签退纬度',
  `sign_out_longitude` decimal(10,6) DEFAULT NULL COMMENT '签退经度',
  `actual_hours` decimal(4,2) DEFAULT NULL COMMENT '实际时长(小时)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0未签到 1已签到 2已签退',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删 1已删',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_enrollment` (`enrollment_id`),
  KEY `idx_activity_user` (`activity_id`, `user_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到签退记录表';

-- ----------------------------
-- 志愿时长汇总表
-- ----------------------------
DROP TABLE IF EXISTS `cv_volunteer_hours`;
CREATE TABLE `cv_volunteer_hours` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `total_hours` decimal(8,2) NOT NULL DEFAULT 0.00 COMMENT '总志愿时长',
  `this_year_hours` decimal(8,2) NOT NULL DEFAULT 0.00 COMMENT '本年度志愿时长',
  `activity_count` int NOT NULL DEFAULT 0 COMMENT '参与活动数',
  `last_update_time` datetime DEFAULT NULL COMMENT '最后更新时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='志愿时长汇总表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `cv_operation_log`;
CREATE TABLE `cv_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `module` varchar(50) NOT NULL COMMENT '模块',
  `operation` varchar(50) NOT NULL COMMENT '操作类型',
  `target_type` varchar(50) DEFAULT NULL COMMENT '目标类型',
  `target_id` bigint DEFAULT NULL COMMENT '目标ID',
  `content` text COMMENT '操作内容',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(500) DEFAULT NULL COMMENT '浏览器UA',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 插入角色数据
INSERT INTO `cv_role` (`role_name`, `role_code`, `description`) VALUES
('学生', 'STUDENT', '普通学生用户'),
('组织者', 'ORGANIZER', '活动组织者'),
('管理员', 'ADMIN', '系统管理员');

-- 插入默认管理员账号 (密码: admin123, MD5加密)
INSERT INTO `cv_user` (`username`, `password`, `real_name`, `student_id`, `status`) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', 'ADMIN001', 1);

-- 管理员分配管理员角色
INSERT INTO `cv_user_role` (`user_id`, `role_id`) VALUES (1, 3);

SET FOREIGN_KEY_CHECKS = 1;