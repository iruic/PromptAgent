package com.example.ai.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        // 1. 配置 DeepSeek 相关参数（替换为你的实际信息）
        String deepSeekBaseUrl = "https://api.deepseek.com/v1"; // DeepSeek 接口基础路径（必须带 /v1）
        String deepSeekApiKey = "sk-ac3a7d01cbc5444899a3af2e6a201ae8"; // 你的 API 密钥
        String deepSeekModel = "deepseek-chat"; // 模型名称（DeepSeek 支持的模型，如 deepseek-coder-v2 等）

        // 2. 构建 OpenAiChatModel（适配 DeepSeek 协议）
        return OpenAiChatModel.builder()
                .baseUrl(deepSeekBaseUrl) // 关键：指定 DeepSeek 接口地址（之前遗漏此配置）
                .apiKey(deepSeekApiKey)
                .modelName(deepSeekModel)
                .temperature(0.7) // 可选：调节生成内容的随机性（0-1，越大越随机）
                .maxTokens(2048) // 可选：单次响应最大 Token 数
                .build();
    }
}