package com.example.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话创建响应DTO
 * 适配 ChatServiceImpl.createSession() 方法的返回逻辑
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionCreateResponse {
    /**
     * 新创建的会话ID（与 ConversationSession 实体的 id 对应，转为String避免前端数字精度丢失）
     */
    private String sessionId;

    /**
     * 会话标题（与请求中的 sessionName 一致，返回给前端展示）
     */
    private String title;

    /**
     * 会话创建时间（与实体的 createdAt 类型一致，使用 LocalDateTime 避免时间戳转换问题）
     */
    private LocalDateTime createTime;

    /**
     * 会话最后更新时间（与实体的 updatedAt 一致，初始创建时与 createTime 相同）
     */
    private LocalDateTime updateTime;

    /**
     * 操作提示消息（补充字段，用于返回"会话创建成功"等提示，解决 setMessage 方法缺失问题）
     */
    private String message;
}