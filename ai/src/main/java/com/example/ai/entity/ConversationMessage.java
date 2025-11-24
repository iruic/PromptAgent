package com.example.ai.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 对话消息实体类，对应数据库表 conversation_message
 * 用于存储单条用户/AI消息
 */
@Entity
@Table(name = "conversation_message")
public class ConversationMessage {

    /**
     * 消息唯一标识
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属会话ID
     */
    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    /**
     * 旧系统用户ID（兼容历史数据）
     */
    @Column(name = "old_user_id")
    private Integer oldUserId;

    /**
     * 发送者类型：1-用户，2-AI助手
     */
    @Column(name = "sender_type", nullable = false)
    private Integer senderType;

    /**
     * 消息类型：text/image/voice/file
     */
    @Column(name = "message_type", nullable = false)
    private String messageType = "text";

    /**
     * 消息内容（文本/资源URL）
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 会话内消息序号（递增）
     */
    @Column(name = "sequence", nullable = false)
    private Integer sequence;

    /**
     * AI响应状态：1-成功，0-失败，2-超时
     */
    @Column(name = "response_status")
    private Integer responseStatus;

    /**
     * 扩展信息（JSON格式）
     */
    @Column(name = "ext_json", columnDefinition = "JSON")
    private String extJson;

    /**
     * 消息发送/生成时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 关联的手机号
     */
    @Column(name = "phone", nullable = false)
    private String phone;

    // 构造方法
    public ConversationMessage() {
    }

    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Integer getOldUserId() {
        return oldUserId;
    }

    public void setOldUserId(Integer oldUserId) {
        this.oldUserId = oldUserId;
    }

    public Integer getSenderType() {
        return senderType;
    }

    public void setSenderType(Integer senderType) {
        this.senderType = senderType;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getSequence() {
        return sequence;
    }

    public void setSequence(Integer sequence) {
        this.sequence = sequence;
    }

    public Integer getResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(Integer responseStatus) {
        this.responseStatus = responseStatus;
    }

    public String getExtJson() {
        return extJson;
    }

    public void setExtJson(String extJson) {
        this.extJson = extJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // 重写toString方法，方便日志输出
    @Override
    public String toString() {
        return "ConversationMessage{" +
                "id=" + id +
                ", sessionId=" + sessionId +
                ", oldUserId=" + oldUserId +
                ", senderType=" + senderType +
                ", messageType='" + messageType + '\'' +
                ", sequence=" + sequence +
                ", responseStatus=" + responseStatus +
                ", phone='" + phone + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    // 枚举类管理状态常量，提高代码可读性
    public static class Constants {
        // 发送者类型
        public static final int SENDER_TYPE_USER = 1;       // 用户
        public static final int SENDER_TYPE_AI = 2;         // AI助手
        public static final int SENDER_TYPE_SYSTEM = 3;     // 系统消息（新增）

        // 消息类型
        public static final String MESSAGE_TYPE_TEXT = "text";     // 文本
        public static final String MESSAGE_TYPE_IMAGE = "image";   // 图片
        public static final String MESSAGE_TYPE_VOICE = "voice";   // 语音
        public static final String MESSAGE_TYPE_FILE = "file";     // 文件

        // AI响应状态
        public static final int RESPONSE_STATUS_SUCCESS = 1;   // 成功
        public static final int RESPONSE_STATUS_FAILURE = 0;   // 失败
        public static final int RESPONSE_STATUS_TIMEOUT = 2;   // 超时
        public static final int RESPONSE_STATUS_PENDING = 3;   // 处理中（新增）
    }
}
