package com.example.ai.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Map;

/**
 * AI聊天响应DTO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatResponse {
    private String response;
    private String sessionId;
    private Long timestamp;
    private TokenUsage usage;

    public ChatResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public ChatResponse(String response) {
        this();
        this.response = response;
    }

    public ChatResponse(String response, String sessionId) {
        this();
        this.response = response;
        this.sessionId = sessionId;
    }
}

/**
 * Token使用情况DTO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
class TokenUsage {
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;

    public TokenUsage(Integer promptTokens, Integer completionTokens) {
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.totalTokens = promptTokens + completionTokens;
    }
}