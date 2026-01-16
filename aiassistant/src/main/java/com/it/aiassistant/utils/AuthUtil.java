// com.it.aiassistant.utils.AuthUtil.java
package com.it.aiassistant.utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthUtil {

    private final JwtUtil jwtUtil;

    /**
     * 从当前请求中获取用户ID（从 JWT token 解析）
     * @param request 当前 HTTP 请求
     * @return 用户ID 字符串，如果无效则返回 null
     */
    public String getCurrentUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7); // 去掉 "Bearer "
        try {
            return jwtUtil.extractUserId(token);
        } catch (Exception e) {
            // token 无效、过期、格式错误等
            return null;
        }
    }

    public String getCurrentUsername(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7); // 去掉 "Bearer "
        try {
            return jwtUtil.extractUsername(token); // ← 直接调用 JwtUtil 的 extractUsername
        } catch (Exception e) {
            return null;
        }
    }
}