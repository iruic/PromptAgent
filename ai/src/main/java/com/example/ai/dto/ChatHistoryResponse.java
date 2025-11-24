package com.example.ai.dto;

import lombok.Data;
import java.util.List;

/**
 * 会话历史消息响应DTO
 * 依赖独立的 MessageDTO 类，不再使用内部类
 */
@Data
public class ChatHistoryResponse {
    /**
     * 会话ID（补充字段，解决 setSessionId 方法缺失问题）
     */
    private String sessionId;

    /**
     * 历史消息列表（改为 List<MessageDTO>，解决类型不匹配问题）
     */
    private List<MessageDTO> messages;

    /**
     * 消息总数（补充字段，解决 setTotal 方法缺失问题）
     */
    private Integer total;
}