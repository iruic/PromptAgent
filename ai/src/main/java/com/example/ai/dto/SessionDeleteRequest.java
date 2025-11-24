package com.example.ai.dto;// com/example/ai/dto/SessionDeleteRequest.java
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SessionDeleteRequest {
    /**
     * 会话ID（必填）
     */
    @NotBlank(message = "sessionId不能为空")
    private String sessionId;
    private String id;
    private String phone;
    private String message;
    /**
     * 访问令牌（必填）
     */
    @NotBlank(message = "请求体中token字段不能为空")
    private String token;
}