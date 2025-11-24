package com.example.ai.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatStreamResponse {
    private String content;
    private String fullContent;
    private long timestamp;
    private boolean complete;
    private boolean error;
    private String errorMessage;
}