package com.example.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StreamResponse {
    private String content;
    private String finishReason; // null, "stop", "length" 等
}
