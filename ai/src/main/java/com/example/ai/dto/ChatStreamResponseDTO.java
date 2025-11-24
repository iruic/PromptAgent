package com.example.ai.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * SSE流式响应DTO（与前端解析逻辑完全对齐）
 * 作用：将AI流式响应封装为标准JSON，避免前端解析错误
 */
@Data // Lombok自动生成public的getter/setter、toString、equals等，无需手动写
public class ChatStreamResponseDTO {
    // AI的部分响应/完整响应内容（前端核心需要的字段）
    private String content;

    // 是否响应完成（true=流式结束，false=还有后续片段）
    private boolean complete = false;

    // 是否发生错误（true=错误，false=正常）
    private boolean error = false;

    // 错误信息（仅error=true时非空）
    private String errorMessage;

    // 响应时间（前端用于显示消息时间，指定ISO格式）
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;


    // ------------------------------ 快速构建方法 ------------------------------
    /**
     * 构建「部分响应」DTO（流式传输中，每次返回的片段）
     * @param partialContent AI的部分响应内容（如“你好”“今天天气”）
     * @return 部分响应DTO
     */
    public static ChatStreamResponseDTO partial(String partialContent) {
        ChatStreamResponseDTO dto = new ChatStreamResponseDTO();
        dto.setContent(partialContent); // 调用Lombok自动生成的public setContent()
        dto.setComplete(false); // 未完成，还有后续片段
        dto.setError(false); // 无错误
        dto.setCreateTime(LocalDateTime.now()); // 当前时间
        return dto;
    }

    /**
     * 构建「完成响应」DTO（流式传输结束，返回完整内容）
     * @param fullContent AI的完整响应内容
     * @return 完成响应DTO
     */
    public static ChatStreamResponseDTO complete(String fullContent) {
        ChatStreamResponseDTO dto = new ChatStreamResponseDTO();
        dto.setContent(fullContent); // 完整内容（可选，前端也可通过片段拼接）
        dto.setComplete(true); // 标记流式结束
        dto.setError(false); // 无错误
        dto.setCreateTime(LocalDateTime.now()); // 当前时间
        return dto;
    }

    /**
     * 构建「错误响应」DTO（流式传输中发生错误）
     * @param errorMsg 错误描述（如“AI服务超时”“网络异常”）
     * @return 错误响应DTO
     */
    public static ChatStreamResponseDTO error(String errorMsg) {
        ChatStreamResponseDTO dto = new ChatStreamResponseDTO();
        dto.setContent(null); // 错误时无有效内容
        dto.setComplete(true); // 错误导致流式结束
        dto.setError(true); // 标记错误
        dto.setErrorMessage(errorMsg); // 错误详情
        dto.setCreateTime(LocalDateTime.now()); // 错误发生时间
        return dto;
    }

    public String getStatus() {
        return "0";
    }
}