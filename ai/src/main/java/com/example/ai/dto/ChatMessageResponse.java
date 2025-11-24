package com.example.ai.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChatMessageResponse {
    private String sessionId;
    private String messageId;
    private String content; // 新增：AI回复内容
    private LocalDateTime createTime; // 新增：消息创建时间
    private String messageType; // 新增：消息类型
    private Integer responseStatus; // 新增：响应状态
    private long timestamp; // 时间戳，可由createTime转换而来
    private TokenUsage usage;

    @Data
    public static class TokenUsage {
        private int promptTokens;
        private int completionTokens;
        private int totalTokens;
    }
}
