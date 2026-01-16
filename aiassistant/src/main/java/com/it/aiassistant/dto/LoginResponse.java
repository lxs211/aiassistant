package com.it.aiassistant.dto;

import lombok.Data;

/**
 * 登录响应数据
 */
@Data
public class LoginResponse {
    /**
     * JWT令牌
     */
    private String token;
    /**
     * 用户ID
     */
    private String userId;
}