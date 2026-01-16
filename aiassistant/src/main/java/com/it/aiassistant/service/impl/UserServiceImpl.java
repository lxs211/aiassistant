package com.it.aiassistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.it.aiassistant.dto.*;
import com.it.aiassistant.entity.User;
import com.it.aiassistant.mapper.UserMapper;
import com.it.aiassistant.service.UserService;
import com.it.aiassistant.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 用户服务实现
 *
 * @author lxs
 * @since 2026-01-11
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;


    @Override
    public Result login(LoginRequest loginRequest) {
        // 1. 验证参数
        if (loginRequest == null || loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            return Result.fail("用户名和密码不能为空");
        }

        // 2. 根据用户名查询用户
        User user = findByUsername(loginRequest.getUsername());
        if (user == null) {
            return Result.fail("用户名或密码错误");
        }

        // 3. 验证密码
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return Result.fail("用户名或密码错误");
        }

        // 4. 验证用户状态
        if (user.getStatus() == 0) {
            return Result.fail("用户已被禁用");
        }

        // 5. 生成JWT令牌
        String token = jwtUtil.generateToken(user, user.getId());

        // 6. 构建响应数据
        LoginResponse  loginResponse = new LoginResponse();
        loginResponse.setToken(token);
        loginResponse.setUserId(user.getId());

        return Result.ok(loginResponse);
    }

    @Override
    public Result register(RegisterRequest registerRequest) {
        // 1. 验证参数
        if (registerRequest == null || registerRequest.getUsername() == null || registerRequest.getPassword() == null) {
            return Result.fail("用户名和密码不能为空");
        }

        // 2. 验证用户名长度
        if (registerRequest.getUsername().length() < 3 || registerRequest.getUsername().length() > 20) {
            return Result.fail("用户名长度必须在3-20个字符之间");
        }

        // 3. 验证密码长度
        if (registerRequest.getPassword().length() < 6) {
            return Result.fail("密码长度不能少于6个字符");
        }

        // 4. 检查用户名是否已存在
        if (findByUsername(registerRequest.getUsername()) != null) {
            return Result.fail("注册失败");
        }

        // 5. 创建用户对象
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setNickname(registerRequest.getNickname());
        user.setEmail(registerRequest.getEmail());
        user.setStatus(1); // 默认启用

        // 6. 保存用户
        boolean saveResult = save(user);
        if (saveResult) {
            return Result.ok("注册成功");
        } else {
            return Result.fail("注册失败，请稍后重试");
        }
    }

    @Override
    public User findByUsername(String username) {
        return lambdaQuery().eq(User::getUsername, username).one();
    }

    @Override
    public Result getCurrentUser(String userId) {
         User user = getById(userId);
          if (user != null) {
             ProfileResponse profileResponse = new ProfileResponse();
             profileResponse.setUserId(user.getId());
             profileResponse.setUsername(user.getUsername());
             profileResponse.setNickname(user.getNickname());
             profileResponse.setEmail(user.getEmail());
             return Result.ok(profileResponse);
          }
           return Result.fail("用户不存在");
    }

    @Override
    public Result updateProfile(ProfileRequest profileRequest) {
        // 1. 获取当前登录用户的认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return Result.fail("用户未登录");
        }

        // 2. 根据用户名查询当前用户
        String username = authentication.getName();
        User user = findByUsername(username);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        // 3. 处理密码修改逻辑
        if (profileRequest.getNewPassword() != null && !profileRequest.getNewPassword().isEmpty()) {
            // 3.1 验证当前密码是否正确
            if (profileRequest.getCurrentPassword() == null || profileRequest.getCurrentPassword().isEmpty()) {
                return Result.fail("修改密码时必须提供当前密码");
            }

            if (!passwordEncoder.matches(profileRequest.getCurrentPassword(), user.getPassword())) {
                return Result.fail("当前密码错误");
            }

            // 3.2 验证新密码和确认密码是否一致
            if (!profileRequest.getNewPassword().equals(profileRequest.getConfirmPassword())) {
                return Result.fail("两次输入的新密码不一致");
            }

            // 3.3 加密并更新新密码
            user.setPassword(passwordEncoder.encode(profileRequest.getNewPassword()));
        }

        // 4. 更新用户基本信息
        if (profileRequest.getNickname() != null) {
            user.setNickname(profileRequest.getNickname());
        }

        if (profileRequest.getEmail() != null) {
            user.setEmail(profileRequest.getEmail());
        }

        // 5. 保存更新后的用户信息
        boolean updateResult = updateById(user);
        if (!updateResult) {
            return Result.fail("更新失败，请稍后重试");
        }

        // 6. 构建响应数据
        ProfileResponse profileResponse = new ProfileResponse();
        profileResponse.setUserId(user.getId());
        profileResponse.setUsername(user.getUsername());
        profileResponse.setNickname(user.getNickname());
        profileResponse.setEmail(user.getEmail());

        return Result.ok(profileResponse);
    }

    @Override
    public List<User> getAllUsers() {
        return list();
    }
}