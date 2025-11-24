package com.example.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改会话名请求DTO
 */
@Data
public class SessionRenameRequest {
    /**
     * 用户令牌（必传，复用现有认证逻辑）
     */
    @NotBlank(message = "令牌不能为空")
    private String token;

    /**
     * 待修改的会话ID（必传，对应ConversationSession的id）
     */
    @NotBlank(message = "会话ID不能为空")
    private String sessionId;

    /**
     * 新会话名（必传，长度限制1-50字符）
     */
    @NotBlank(message = "新会话名不能为空")
    @Size(min = 1, max = 50, message = "会话名长度需在1-50字符之间")
    private String newSessionName;
}