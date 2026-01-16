package com.it.aiassistant.dto;

import lombok.Data;

/**
 * 注册请求DTO
 *
 * @author lxs
 * @since 2026-01-11
 */
@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String nickname;
    private String email;
}