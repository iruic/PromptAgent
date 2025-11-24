package com.example.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 会话创建请求DTO
 * 适配 ChatServiceImpl.createSession() 方法的参数需求
 */
@Data
public class SessionCreateRequest {

    /**
     * 用户手机号（必传，用于关联会话归属）
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 会话名称（对应原代码中的 sessionName，用于会话标题展示）
     * 默认为"新会话"，用户可自定义
     */
    private String sessionName = "新会话";

    /**
     * 旧系统用户ID（兼容历史数据，对应 ConversationSession 实体的 oldUserId 字段）
     * 非必传，可为 null（根据业务场景决定是否加 @NotNull 校验）
     */
    private Integer oldUserId;

    /**
     * 请求时间戳（原有字段，用于防重复提交或时间校验）
     */
    private long timestamp;
}