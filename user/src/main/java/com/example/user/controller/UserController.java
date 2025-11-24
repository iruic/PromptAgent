package com.example.user.controller;

import com.example.user.common.Result;
import com.example.user.dto.UserLoginDTO;
import com.example.user.dto.UserRegisterDTO;
import com.example.user.entity.User;
import com.example.user.service.AuthService;
import com.example.user.service.UserService;
import com.example.user.utils.JwtTokenUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户控制器（重构版）
 * 处理用户注册、登录、令牌刷新等核心业务，统一JSON请求/响应格式
 */
@Slf4j
@RestController
@RequestMapping("/users")
@Tag(name = "用户管理", description = "用户注册、登录、令牌刷新接口（JSON格式交互）")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    /**
     * 用户注册接口
     * @param registerDTO 注册参数（JSON格式）
     * @return 注册结果（标准化JSON响应）
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "使用手机号和密码注册新用户，请求/响应均为JSON格式")
    public Result<String> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        try {
            String resultMsg = userService.register(registerDTO);
            return Result.success("注册成功", resultMsg);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("用户注册失败: {}", e.getMessage(), e);
            return Result.error("注册失败，请稍后重试");
        }
    }

    /**
     * 用户登录接口
     * @param loginDTO 登录参数（JSON格式）
     * @return 登录结果（包含JWT令牌的JSON响应）
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用手机号和密码登录，成功返回JWT令牌（JSON格式）")
    public Result<UserLoginDTO> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        User user = userService.login(loginDTO);
        Result<String> tokenResult = authService.generateToken(user.getPhone());

        if (!tokenResult.isSuccess()) {
            return Result.error(500, "令牌生成失败：" + tokenResult.getMessage());
        }

        UserLoginDTO loginResult = new UserLoginDTO();
        loginResult.setUsername(user.getUsername());
        loginResult.setPhone(user.getPhone());
        loginResult.setToken(tokenResult.getData()); // 响应中保留token
        loginResult.setExpireTime(3600L);

        return Result.success("登录成功", loginResult);
    }

    /**
     * 刷新令牌接口
     * //@param authorization 请求头中的Authorization令牌
     * @return 新令牌（标准化JSON响应）
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "刷新令牌", description = "使用Authorization头中的JWT令牌获取新令牌")
    public Result<String> refreshToken(HttpServletRequest request) {
        // 从Authorization头提取旧令牌（复用工具类）
        Result<String> tokenResult = JwtTokenUtils.extractTokenFromHeader(request);
        if (!tokenResult.isSuccess()) {
            return Result.error(tokenResult.getCode(), tokenResult.getMessage());
        }

        // 调用AuthService刷新令牌
        Result<String> refreshResult = authService.refreshToken(tokenResult.getData());
        if (!refreshResult.isSuccess()) {
            return Result.error(401, "令牌刷新失败：" + refreshResult.getMessage());
        }

        return Result.success("令牌刷新成功", refreshResult.getData()); // 响应中保留新token
    }
}