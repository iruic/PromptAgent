package com.example.user.controller;

import com.example.user.common.Result;
import com.example.user.service.AuthService;
import com.example.user.utils.JwtTokenUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证接口", description = "令牌生成、验证、刷新相关接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/token")
    @Operation(summary = "生成令牌", description = "根据手机号生成JWT令牌")
    public Result<String> generateToken(@RequestParam String phone) {
        return authService.generateToken(phone);
    }

    /**
     * 令牌验证接口（从Authorization头获取token）
     * 已移除旧的通过@RequestParam接收token的方法，解决映射冲突
     */
    @GetMapping("/validate")
    @Operation(summary = "令牌验证", description = "从Authorization头获取令牌并验证有效性")
    public Result<Boolean> validateToken(HttpServletRequest request) {
        // 1. 从请求头提取令牌
        Result<String> tokenResult = JwtTokenUtils.extractTokenFromHeader(request);
        if (!tokenResult.isSuccess()) {
            return Result.error(tokenResult.getCode(), tokenResult.getMessage(), false);
        }

        // 2. 调用AuthService验证令牌
        return authService.validateToken(tokenResult.getData());
    }

    /**
     * 刷新令牌接口（从Authorization头获取旧token）
     * 已移除可能存在的冲突方法
     */
    @PostMapping("/refresh")
    @Operation(summary = "刷新令牌", description = "从Authorization头获取旧令牌并刷新")
    public Result<String> refreshToken(HttpServletRequest request) {
        // 1. 从请求头提取旧令牌
        Result<String> tokenResult = JwtTokenUtils.extractTokenFromHeader(request);
        if (!tokenResult.isSuccess()) {
            return Result.error(tokenResult.getCode(), tokenResult.getMessage());
        }

        // 2. 调用AuthService刷新令牌
        return authService.refreshToken(tokenResult.getData());
    }

    // 其他端点...
}
