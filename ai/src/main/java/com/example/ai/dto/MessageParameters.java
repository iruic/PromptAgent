package com.example.ai.dto;

import lombok.Data;

@Data
public class MessageParameters {
    private double temperature = 0.7;
    private int maxTokens = 1000;
    private double topP = 0.9;
}
