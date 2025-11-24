package com.example.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话列表项DTO
 * 用于 SessionListResponse 中封装单个会话的核心信息（隐藏数据库实体的冗余字段）
 */
@Data
public class SessionDTO {
    /**
     * 会话ID（转为String，避免前端处理Long类型时的精度丢失）
     */
    private String sessionId;

    /**
     * 会话名称（对应实体的 sessionTitle 字段，用于前端展示）
     */
    private String sessionName;

    /**
     * 会话最后更新时间（对应实体的 updatedAt 字段，用于前端排序/展示）
     */
    private LocalDateTime updateTime;

    /**
     * 会话状态（对应实体的 status 字段，如1=活跃、2=已关闭，用于前端状态展示）
     */
    private Integer status;
}