package com.example.ai.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * 对话会话实体类，对应数据库表 conversation_session
 * 用于聚合单轮聊天上下文
 */
@Entity
@Table(name = "conversation_session")
public class ConversationSession {
    /**
     * 会话唯一标识
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 旧系统用户ID（兼容历史数据）
     */
    @Column(name = "old_user_id")
    private Integer oldUserId;

    /**
     * 会话标题
     */
    @Column(name = "session_title", length = 200)
    private String sessionTitle;

    /**
     * 会话状态：0-活跃，1-已删除（与数据库约束ck_session_status保持一致）
     */
    @Column(name = "status", nullable = false)
    private Integer status;

    /**
     * 会话开始时间
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * 会话结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 会话过期时间
     */
    @Column(name = "expire_time")
    private LocalDateTime expireTime;

    /**
     * 会话记录创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 会话信息更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 关联的手机号
     */
    @Column(name = "phone", nullable = false)
    private String phone;

    /**
     * 会话最后活跃时间
     */
    @Column(name = "last_active_time")
    private LocalDateTime lastActiveTime;

    // 构造方法
    public ConversationSession() {
    }

    // 自动填充时间字段
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.startTime = LocalDateTime.now();
        this.lastActiveTime = LocalDateTime.now();
        // 新会话默认设为活跃状态（0）
        this.status = Constants.STATUS_ACTIVE;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        this.lastActiveTime = LocalDateTime.now();
    }

    // Getter/Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getOldUserId() {
        return oldUserId;
    }

    public void setOldUserId(Integer oldUserId) {
        this.oldUserId = oldUserId;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDateTime getLastActiveTime() {
        return lastActiveTime;
    }

    public void setLastActiveTime(LocalDateTime lastActiveTime) {
        this.lastActiveTime = lastActiveTime;
    }

    @Override
    public String toString() {
        return "ConversationSession{" +
                "id=" + id +
                ", oldUserId=" + oldUserId +
                ", sessionTitle='" + sessionTitle + '\'' +
                ", status=" + status +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", expireTime=" + expireTime +
                ", phone='" + phone + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", lastActiveTime=" + lastActiveTime +
                '}';
    }

    // 会话状态常量定义（与数据库约束ck_session_status保持一致：仅0和1）
    public static class Constants {
        public static final int STATUS_ACTIVE = 0;      // 活跃（默认状态）
        public static final int STATUS_DELETED = 1;     // 已删除（逻辑删除，符合约束）
        // 注意：若需要"已关闭"、"已归档"等状态，需先修改数据库约束（如ALTER TABLE允许更多值）
    }
}
