package com.it.aiassistant.dto;

import lombok.Data;

@Data
public class ProfileResponse {
    private String userId;
    private String username;
    private String nickname;
    private String email;
}
