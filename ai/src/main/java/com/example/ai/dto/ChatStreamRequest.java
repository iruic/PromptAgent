package com.example.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChatStreamRequest {
    @NotBlank(message = "消息内容不能为空")
    private String message;

    private String sessionId;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    private long timestamp;

    private StreamMessageParameters parameters = new StreamMessageParameters();


    /**
     * 用户消息内容（对应 Service 层 request.getContent()）
     */
    @NotBlank(message = "消息内容不能为空")
    private String content;
    private String id;
    private String isStream;
    private String userMessageId;
    private String requestId;
    /**
     * 消息类型（text/image/voice，对应 Service 层 request.getMessageType()）
     * 默认为文本类型，避免空指针
     */
    private String messageType = "text";

    /**
     * 完整AI响应（用于流式结束后保存完整消息，对应 Service 层 request.getFullAiResponse()）
     * 非必传，流式过程中前端逐段拼接后回传
     */
    private String fullAiResponse;
    /**
     * 访问令牌（新增，必填）
     */
    @NotBlank(message = "请求体中token字段不能为空")
    private String token;

    @Data
    public static class StreamMessageParameters {
        private double temperature = 0.7;
        private int maxTokens = 500;
        private boolean stream = true;
    }
}
