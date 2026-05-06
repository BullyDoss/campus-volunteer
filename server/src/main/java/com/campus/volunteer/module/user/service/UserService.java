package com.campus.volunteer.module.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.volunteer.common.constants.ErrorCode;
import com.campus.volunteer.common.exception.BusinessException;
import com.campus.volunteer.module.user.dto.LoginDTO;
import com.campus.volunteer.module.user.dto.RegisterDTO;
import com.campus.volunteer.module.user.entity.Role;
import com.campus.volunteer.module.user.entity.User;
import com.campus.volunteer.module.user.entity.UserRole;
import com.campus.volunteer.module.user.mapper.RoleMapper;
import com.campus.volunteer.module.user.mapper.UserMapper;
import com.campus.volunteer.module.user.mapper.UserRoleMapper;
import com.campus.volunteer.module.user.vo.UserVO;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.SecureUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;

    public UserService(UserMapper userMapper, RoleMapper roleMapper, UserRoleMapper userRoleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
    }

    public UserVO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
        );

        if (user == null) {
            throw new BusinessException(ErrorCode.User.USER_NOT_FOUND, "用户不存在");
        }

        if (!SecureUtil.md5(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(ErrorCode.User.PASSWORD_ERROR, "密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.User.ACCOUNT_DISABLED, "账号已被禁用");
        }

        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        UserVO vo = convertToVO(user);
        vo.setToken(token);
        return vo;
    }

    @Transactional
    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.User.USER_EXISTS, "用户名已存在");
        }

        count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStudentId, dto.getStudentId())
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.User.USER_EXISTS, "学号已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(SecureUtil.md5(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setStudentId(dto.getStudentId());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        userMapper.insert(user);

        Role studentRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, "STUDENT")
        );
        if (studentRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(studentRole.getId());
            userRoleMapper.insert(userRole);
        }
    }

    public UserVO getCurrentUser() {
        Object loginId = StpUtil.getLoginId();
        User user = userMapper.selectById(Long.valueOf(loginId.toString()));
        if (user == null) {
            throw new BusinessException(ErrorCode.User.USER_NOT_FOUND, "用户不存在");
        }
        return convertToVO(user);
    }

    public void logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout();
        }
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        List<Long> roleIds = userRoleMapper.selectList(
                        new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId()))
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());

        if (!roleIds.isEmpty()) {
            List<Role> roles = roleMapper.selectBatchIds(roleIds);
            vo.setRoles(roles.stream().map(Role::getRoleCode).collect(Collectors.toList()));
        }
        return vo;
    }
}