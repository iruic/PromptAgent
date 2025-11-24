package com.example.ai.dto;// com/example/ai/dto/ChatHistoryRequest.java
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatHistoryRequest {
    /**
     * 会话ID（必填）
     */
    @NotBlank(message = "sessionId不能为空")
    private String sessionId;

    /**
     * 访问令牌（必填）
     */
    @NotBlank(message = "请求体中token字段不能为空")
    private String token;
    @NotBlank(message = "请求体中phone字段不能为空")
    private String phone;
}