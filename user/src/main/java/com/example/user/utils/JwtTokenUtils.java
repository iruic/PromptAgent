package com.example.user.utils;

import com.example.user.common.Result;
import jakarta.servlet.http.HttpServletRequest;

public class JwtTokenUtils {

    /**
     * 从HttpServletRequest中提取Authorization头的令牌
     * 自动处理 Bearer 前缀（如：Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...）
     */
    public static Result<String> extractTokenFromHeader(HttpServletRequest request) {
        // 1. 获取Authorization请求头
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.trim().isEmpty()) {
            return Result.error(401, "Authorization请求头不能为空");
        }

        // 2. 处理Bearer前缀（若存在）
        String token;
        if (authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7).trim(); // 剥离"Bearer "，取后面的token
        } else {
            token = authHeader.trim(); // 无前缀则直接使用
        }

        // 3. 校验令牌非空
        if (token.isEmpty()) {
            return Result.error(401, "Authorization头中的令牌不能为空");
        }

        return Result.success("令牌提取成功", token);
    }
}