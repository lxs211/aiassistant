package com.it.aiassistant.dto;

import lombok.Data;

/**
 * 登录请求DTO
 *
 * @author lxs
 * @since 2026-01-11
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}