package com.example.ai.dto;

import java.util.Date;

public class TokenCheckResponse {
    private boolean valid;          // 令牌是否有效
    private boolean expiringSoon;   // 令牌是否即将过期
    private String message;         // 验证消息
    private String phone;           // 令牌中的手机号
    private Date issuedAt;          // 令牌签发时间
    private Date expiration;        // 令牌过期时间

    // 默认构造函数
    public TokenCheckResponse() {
    }

    // 带参数构造函数
    public TokenCheckResponse(boolean valid, boolean expiringSoon, String message, String phone, Date issuedAt, Date expiration) {
        this.valid = valid;
        this.expiringSoon = expiringSoon;
        this.message = message;
        this.phone = phone;
        this.issuedAt = issuedAt;
        this.expiration = expiration;
    }

    // Getter 和 Setter 方法
    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public boolean isExpiringSoon() {
        return expiringSoon;
    }

    public void setExpiringSoon(boolean expiringSoon) {
        this.expiringSoon = expiringSoon;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Date issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Date getExpiration() {
        return expiration;
    }

    public void setExpiration(Date expiration) {
        this.expiration = expiration;
    }

    @Override
    public String toString() {
        return "TokenCheckResponse{" +
                "valid=" + valid +
                ", expiringSoon=" + expiringSoon +
                ", message='" + message + '\'' +
                ", phone='" + phone + '\'' +
                ", issuedAt=" + issuedAt +
                ", expiration=" + expiration +
                '}';
    }
}