package com.it.aiassistant.controller;
import com.it.aiassistant.dto.LoginRequest;
import com.it.aiassistant.dto.ProfileRequest;
import com.it.aiassistant.dto.RegisterRequest;
import com.it.aiassistant.dto.Result;
import com.it.aiassistant.service.UserService;
import com.it.aiassistant.utils.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest loginRequest) {
        return userService.login(loginRequest);
    }

    /**
     * 用户注册
     *
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result register(@RequestBody RegisterRequest registerRequest) {
        return userService.register(registerRequest);
    }

    /**
     * 用户登出
     *
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result logout() {
        // 登出逻辑主要在前端处理，后端返回成功结果
        return Result.ok("登出成功");
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/profile")
    public Result getProfile(HttpServletRequest request) {
        String userId = authUtil.getCurrentUserId(request);
        // 实现获取用户信息的逻辑
        return userService.getCurrentUser(userId);
    }

    /**
     * 更新用户信息
     *
     * @param profileRequest 更新请求
     * @return 更新结果
     */
    @PutMapping("/profile")
    public Result updateProfile(@RequestBody ProfileRequest profileRequest) {
        // 实现更新用户信息的逻辑
        return userService.updateProfile(profileRequest);
    }


}
