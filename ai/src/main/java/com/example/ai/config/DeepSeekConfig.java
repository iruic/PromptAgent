package com.example.ai.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel; // 非流式模型
import dev.langchain4j.model.openai.OpenAiStreamingChatModel; // 流式模型
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeepSeekConfig {
    @Value("${langchain4j.open-ai.chat-model.base-url}")
    private String baseUrl;

    private String apiKey="sk-ac3a7d01cbc5444899a3af2e6a201ae8";
    @Value("${langchain4j.open-ai.chat-model.model-name}")
    private String modelName;

    // 1. 非流式模型：专门用于同步调用 generate 方法（解决你的错误）
    @Bean
    public OpenAiChatModel openAiChatModel() { // 非流式模型Bean
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .build();
    }

    // 2. 流式模型：仅用于 processStreamChat 方法的流式响应
    @Bean
    public OpenAiStreamingChatModel openAiStreamingChatModel() {
        return OpenAiStreamingChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .build();
    }
    ChatLanguageModel model = OpenAiChatModel.builder()
            .baseUrl(baseUrl)
            .apiKey(apiKey)
            .modelName(modelName).build();
}