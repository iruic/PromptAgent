package com.example.ai.dto;

import lombok.Data;

// 请求体DTO
@Data
public  class SessionRequest {
    private String phone;
    private String token;
}
