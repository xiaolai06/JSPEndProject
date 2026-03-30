package com.example.jspendproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.jspendproject.common.enums.ResultCode;
import com.example.jspendproject.common.enums.UserRole;
import com.example.jspendproject.common.enums.UserStatus;
import com.example.jspendproject.common.exception.BusinessException;
import com.example.jspendproject.dto.AuthLoginDTO;
import com.example.jspendproject.dto.AuthRegisterDTO;
import com.example.jspendproject.entity.User;
import com.example.jspendproject.mapper.UserMapper;
import com.example.jspendproject.service.UserService;
import com.example.jspendproject.utils.JwtTokenProvider;
import com.example.jspendproject.utils.MD5Util;
import com.example.jspendproject.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(AuthRegisterDTO dto) {
        // 0. 两次密码一致性校验
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_NOT_MATCH);
        }

        // 1. 用户名唯一性校验
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (this.baseMapper.selectOne(wrapper) != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        // 2. 组装实体并写库
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(MD5Util.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setRole(UserRole.STUDENT);     // 默认学生角色
        user.setStatus(UserStatus.ACTIVE);  // 默认正常状态
        this.baseMapper.insert(user);

        log.info("[注册成功] userId={}, username={}", user.getId(), user.getUsername());
    }

    @Override
    public LoginVO login(AuthLoginDTO dto) {
        // 1. 查用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = this.baseMapper.selectOne(wrapper);

        // 2. 账号密码校验
        if (user == null || !user.getPassword().equals(MD5Util.encode(dto.getPassword()))) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        // 3. 状态校验
        if (user.getStatus() == UserStatus.DISABLED) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 4. 生成JWT
        String token = jwtTokenProvider.generateToken(
                user.getId(),
                user.getRole().getCode(),
                user.getUsername()
        );

        // 5. 组装返回VO
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole().getCode());

        log.info("[登录成功] userId={}, username={}", user.getId(), user.getUsername());
        return vo;
    }
}
