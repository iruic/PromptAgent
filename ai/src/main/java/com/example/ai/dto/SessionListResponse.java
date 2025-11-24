package com.example.ai.dto;

import lombok.Data;

import java.util.List;

/**
 * 会话列表响应DTO
 * 对应 getSessionList 方法的返回结果，包含会话列表、总数、查询手机号等信息
 */
@Data
public class SessionListResponse {
    /**
     * 会话列表（核心数据，每个元素是 SessionDTO 类型）
     */
    private List<SessionDTO> sessionList;

    /**
     * 会话总数（用于前端分页或数量展示）
     */
    private Integer total;
    private String tonken;

    /**
     * 查询的手机号（用于前端确认当前查询的用户，可选字段）
     */
    private String phone;

    public String getToken() {
        return tonken;
    }
    public String getPhone() {
        return phone;
    }
}