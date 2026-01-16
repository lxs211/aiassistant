package com.it.aiassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.it.aiassistant.dto.LoginRequest;
import com.it.aiassistant.dto.ProfileRequest;
import com.it.aiassistant.dto.RegisterRequest;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.entity.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author lxs
 * @since 2026-01-11
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 登录结果
     */
    Result login(LoginRequest loginRequest);

    /**
     * 用户注册
     *
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    Result register(RegisterRequest registerRequest);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User findByUsername(String username);


    Result getCurrentUser(String userId);

    Result updateProfile(ProfileRequest profileRequest);

    List<User> getAllUsers();
}