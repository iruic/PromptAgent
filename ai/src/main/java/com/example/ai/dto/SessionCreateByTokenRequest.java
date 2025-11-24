package com.example.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建新会话的请求DTO（包含Token用于权限校验）
 * 适配 /chat/session 接口，需传递会话名称、旧用户ID等核心参数
 */
@Data
public class SessionCreateByTokenRequest {

    /**
     * 用户令牌（必填，用于权限校验+解析手机号）
     */
    @NotBlank(message = "token不能为空")
    private String token;

    /**
     * 会话名称（必填，前端自定义，如“AI助手对话1”）
     */
    @NotBlank(message = "会话名称不能为空")
    private String sessionName;

    /**
     * 旧用户ID（必填，从Service层 `createSession` 方法可知该参数为业务必需）
     */
    @NotBlank(message = "oldUserId不能为空")
    private String oldUserId;

    /**
     * 手机号（非必填，最终从Token解析，此处预留可用于前端冗余传递，后端以Token解析结果为准）
     */
    private String phone;
    private String title;
}