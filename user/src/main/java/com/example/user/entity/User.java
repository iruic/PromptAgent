package com.example.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应数据库中的user表
 */
@Data
@Entity
@Table(name = "user")
@DynamicInsert
@DynamicUpdate
public class User {

    /**
     * 用户ID（自增，非主键，依赖数据库AUTO_INCREMENT）
     */
    @Column(name = "id", nullable = false, insertable = false, updatable = false)
    private Long id;  // 类型为Long，匹配数据库BIGINT

    /**
     * 注册手机号（作为主键）
     */
    @Id  // 主键注解保留在phone字段
    @Column(name = "phone", nullable = false, length = 11, unique = true)
    private String phone;

    /**
     * 用户昵称
     */
    @Column(name = "username", nullable = false, length = 50, unique = true)
    private String username;

    /**
     * BCrypt加密后的登录密码
     */
    @JsonIgnore
    @Column(name = "password", nullable = false, length = 100)
    private String password;

    /**
     * 用户邮箱
     */
    @Column(name = "email", length = 100, unique = true)
    private String email;

    /**
     * 用户角色：0-普通用户，1-管理员，2-测试用户
     */
    @Column(name = "role", nullable = false)
    private Integer role = 0;

    /**
     * 账号状态：1-正常，0-禁用
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;

    /**
     * 最后登录时间
     */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    /**
     * 账号创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 账号信息更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 自动设置创建时间
     */
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 自动更新时间
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
