package com.example.ai;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.junit.Test;

import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

public class TestOpenAI {

    @Test
    public void chatWithOpenAI() {
        try {
            // 设置系统输出流使用UTF-8编码
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

            ChatLanguageModel model = OpenAiChatModel.builder()
                    .baseUrl("http://langchain4j.dev/demo/openai/v1")
                    .apiKey("demo")
                    .modelName("gpt-4o-mini")
                    .build();

            String answer = model.chat("中国四大淡水湖");
            System.out.println(answer);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}