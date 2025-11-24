package com.example.user.service;

import com.example.user.common.Result;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class AuthService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        if (jwtSecret == null || jwtSecret.length() < 64) {
            throw new IllegalArgumentException("JWT密钥长度不足，至少需要64个字符");
        }
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * 生成JWT令牌
     */
    public Result<String> generateToken(String phone) {
        try {
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + jwtExpiration);

            String token = Jwts.builder()
                    .setSubject(phone)
                    .setIssuedAt(now)
                    .setExpiration(expiryDate)
                    .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                    .compact();

            return Result.success("令牌生成成功", token);
        } catch (Exception e) {
            return Result.error(500, "令牌生成失败: " + e.getMessage());
        }
    }

    /**
     * 从JWT令牌中提取手机号
     */
    public Result<String> getPhoneFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return Result.success("手机号提取成功", claims.getSubject());
        } catch (Exception e) {
            return Result.error(401, "无效的JWT令牌: " + e.getMessage());
        }
    }

    /**
     * 验证JWT令牌有效性
     */
    public Result<Boolean> validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return Result.success("令牌验证成功", true);
        } catch (Exception ex) {
            return Result.error(401, "令牌验证失败", false);
        }
    }

    /**
     * 获取JWT令牌的过期时间
     */
    public Result<Date> getExpirationDateFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return Result.success("过期时间获取成功", claims.getExpiration());
        } catch (Exception e) {
            return Result.error(401, "无法从令牌中提取过期时间: " + e.getMessage());
        }
    }

    /**
     * 检查JWT令牌是否即将过期
     */
    public Result<Boolean> isTokenExpiringSoon(String token) {
        try {
            Result<Date> expirationResult = getExpirationDateFromToken(token);
            if (!expirationResult.isSuccess()) {
                return Result.error(expirationResult.getCode(), "获取过期时间失败", true);
            }

            Date expiration = expirationResult.getData();
            long timeUntilExpiration = expiration.getTime() - System.currentTimeMillis();
            boolean isExpiringSoon = timeUntilExpiration < (jwtExpiration / 4);

            return Result.success("令牌过期状态检查成功", isExpiringSoon);
        } catch (Exception e) {
            return Result.error(500, "检查令牌过期状态失败: " + e.getMessage(), true);
        }
    }

    /**
     * 刷新JWT令牌
     */
    public Result<String> refreshToken(String token) {
        try {
            Result<Boolean> validationResult = validateToken(token);
            if (!validationResult.isSuccess() || !validationResult.getData()) {
                return Result.error(401, "无法刷新无效的令牌");
            }

            Result<String> phoneResult = getPhoneFromToken(token);
            if (!phoneResult.isSuccess()) {
                return Result.error(phoneResult.getCode(), "无法从令牌中提取手机号");
            }

            return generateToken(phoneResult.getData());
        } catch (Exception e) {
            return Result.error(500, "令牌刷新失败: " + e.getMessage());
        }
    }

    /**
     * 获取令牌的剩余有效时间（毫秒）
     */
    public Result<Long> getRemainingTime(String token) {
        try {
            Result<Date> expirationResult = getExpirationDateFromToken(token);
            if (!expirationResult.isSuccess()) {
                return Result.error(expirationResult.getCode(), "获取过期时间失败", 0L);
            }

            Date expiration = expirationResult.getData();
            long remainingTime = expiration.getTime() - System.currentTimeMillis();
            return Result.success("剩余时间计算成功", Math.max(remainingTime, 0));
        } catch (Exception e) {
            return Result.error(500, "计算剩余时间失败: " + e.getMessage(), 0L);
        }
    }

    /**
     * 获取令牌的剩余有效时间（秒）
     */
    public Result<Long> getRemainingTimeInSeconds(String token) {
        Result<Long> result = getRemainingTime(token);
        if (result.isSuccess()) {
            return Result.success("剩余时间计算成功", result.getData() / 1000);
        }
        return result;
    }
}