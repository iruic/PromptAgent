package com.example.ai.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Map;

/**
 * AI聊天请求DTO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatRequest {
    private String message;
    private String sessionId;
    private Long timestamp;
    private Map<String, Object> parameters; // 扩展参数，如temperature等

    public ChatRequest() {
        this.timestamp = System.currentTimeMillis();
    }

    public ChatRequest(String message) {
        this();
        this.message = message;
    }

    public ChatRequest(String message, String sessionId) {
        this();
        this.message = message;
        this.sessionId = sessionId;
    }
}