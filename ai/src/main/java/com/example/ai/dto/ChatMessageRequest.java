package com.example.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 聊天消息请求DTO（普通模式）
 */
@Data
public class ChatMessageRequest {
    /**
     * 会话ID（必填）
     */
    @NotBlank(message = "sessionId不能为空")
    private String sessionId;
    /**
     * 消息内容（必填）
     */
    @NotBlank(message = "消息内容不能为空")
    private String message;
    /**
     * 消息类型（如TEXT/IMAGE，非必填，默认TEXT）
     */
    private String messageType;
    /**
     * 访问令牌（新增，必填）
     */
    @NotBlank(message = "请求体中token字段不能为空")
    private String token;
    /**
     * 用户发送的消息内容（兼容message字段，用于不同场景的内容获取）
     * 不能为空，确保消息有实际内容
     */
    @NotBlank(message = "消息内容不能为空")
    private String content;
}
