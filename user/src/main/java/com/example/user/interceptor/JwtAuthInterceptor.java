package com.example.user.interceptor;

import com.example.user.common.Result;
import com.example.user.service.AuthService;
import com.example.user.utils.JwtTokenUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;
    private final ObjectMapper objectMapper; // 用于将Result转为JSON响应

    /**
     * 预处理：拦截需要权限的接口，验证Authorization头的令牌
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 提取令牌
        Result<String> tokenResult = JwtTokenUtils.extractTokenFromHeader(request);
        if (!tokenResult.isSuccess()) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(tokenResult));
            return false; // 拦截请求，不继续执行
        }

        // 2. 验证令牌有效性
        Result<Boolean> validateResult = authService.validateToken(tokenResult.getData());
        if (!validateResult.isSuccess() || !validateResult.getData()) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(validateResult));
            return false; // 令牌无效，拦截请求
        }

        // 3. 令牌有效：将手机号存入请求属性，方便后续接口使用（如获取当前登录用户）
        Result<String> phoneResult = authService.getPhoneFromToken(tokenResult.getData());
        if (phoneResult.isSuccess()) {
            request.setAttribute("currentUserPhone", phoneResult.getData());
        }

        return true; // 令牌有效，继续执行接口逻辑
    }
}