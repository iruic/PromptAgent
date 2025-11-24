package com.example.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 修改会话名响应DTO
 */
@Data
public class SessionRenameResponse {
    /**
     * 会话ID（与请求一致）
     */
    private String sessionId;

    /**
     * 修改后的会话名
     */
    private String sessionName;

    /**
     * 最后更新时间（修改时自动刷新）
     */
    private LocalDateTime updatedAt;

    /**
     * 会话状态（冗余返回，确保前端状态一致）
     */
    private Integer status;
}