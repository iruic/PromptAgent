package com.example.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单条消息DTO（独立类，用于封装会话历史中的消息信息）
 */
@Data
public class MessageDTO {
    /**
     * 消息唯一ID（对应 ConversationMessage 实体的 id，转为String避免前端精度丢失）
     */
    private String messageId;

    /**
     * 消息内容（对应实体的 content 字段）
     */
    private String content;

    /**
     * 发送者角色（USER/AI，对应实体的 senderType 字段）
     */
    private String sender;

    /**
     * 消息创建时间（对应实体的 createdAt 字段，保持 LocalDateTime 类型）
     */
    private LocalDateTime createTime;

    /**
     * 消息类型（text/image/voice，对应实体的 messageType 字段）
     */
    private String messageType;

    /**
     * 消息序号（会话内的递增序号，对应实体的 sequence 字段）
     */
    private Integer sequence;
}