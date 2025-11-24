package com.example.ai.service;

import com.example.ai.common.Result;
import com.example.ai.dto.TokenCheckResponse;

public interface AuthService {

    /**
     * 生成令牌
     * @param phone 手机号
     * @return 包含令牌的Result对象
     */
    Result<String> generateToken(String phone);

    /**
     * 验证令牌是否有效
     * @param token 令牌字符串
     * @return 包含验证结果的Result对象
     */
    Result<Boolean> validateToken(String token);

    /**
     * 刷新令牌
     * @param token 旧令牌
     * @return 包含新令牌的Result对象
     */
    Result<String> refreshToken(String token);

    /**
     * 检查令牌是否即将过期
     * @param token 令牌字符串
     * @return 即将过期返回true，否则返回false
     */
    boolean isTokenExpiringSoon(String token);

    /**
     * 检查令牌详细信息
     * @param token 令牌字符串
     * @return 令牌检查响应对象
     */
    TokenCheckResponse checkToken(String token);

    /**
     * 从令牌中获取手机号
     * @param token 令牌字符串
     * @return 手机号
     */
    String getPhoneFromToken(String token);
}