package com.example.ai.service;

import com.example.ai.common.Result;
import com.example.ai.dto.TokenCheckResponse;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class AuthServiceImpl implements AuthService {

    private final SecretKey secretKey;
    private final long tokenExpiration; // 令牌过期时间（毫秒）
    private final long refreshThreshold; // 刷新阈值（毫秒），在此时间内过期则认为是即将过期

    // 从配置文件中读取密钥和过期时间
    public AuthServiceImpl(
            @Value("${jwt.secret:mySecretKeyForAIChatApplication2024}") String secret,
            @Value("${jwt.expiration:7200000}") long tokenExpiration, // 默认2小时
            @Value("${jwt.refresh-threshold:300000}") long refreshThreshold // 默认5分钟
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.tokenExpiration = tokenExpiration;
        this.refreshThreshold = refreshThreshold;
    }

    @Override
    public Result<String> generateToken(String phone) {
        try {
            if (phone == null || phone.trim().isEmpty()) {
                return Result.error(400, "手机号不能为空");
            }

            // 验证手机号格式
            if (!isValidPhone(phone)) {
                return Result.error(400, "手机号格式不正确");
            }

            Date now = new Date();
            Date expiration = new Date(now.getTime() + tokenExpiration);

            // 构建JWT令牌
            String token = Jwts.builder()
                    .setSubject(phone)
                    .setIssuedAt(now)
                    .setExpiration(expiration)
                    .signWith(secretKey, SignatureAlgorithm.HS256)
                    .compact();

            return Result.success("令牌生成成功", token);

        } catch (Exception e) {
            return Result.error(500, "令牌生成失败: " + e.getMessage());
        }
    }

    @Override
    public Result<Boolean> validateToken(String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                return Result.success("令牌为空", false);
            }

            // 解析令牌
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);

            // 检查是否过期
            Claims claims = claimsJws.getBody();
            Date expiration = claims.getExpiration();
            if (expiration.before(new Date())) {
                return Result.success("令牌已过期", false);
            }

            // 验证手机号格式
            String phone = claims.getSubject();
            if (!isValidPhone(phone)) {
                return Result.success("令牌中的手机号格式无效", false);
            }

            return Result.success("令牌有效", true);

        } catch (ExpiredJwtException e) {
            return Result.success("令牌已过期", false);
        } catch (SignatureException e) {
            return Result.success("令牌签名无效", false);
        } catch (MalformedJwtException e) {
            return Result.success("令牌格式错误", false);
        } catch (Exception e) {
            return Result.success("令牌验证失败: " + e.getMessage(), false);
        }
    }

    @Override
    public Result<String> refreshToken(String token) {
        try {
            // 首先验证原令牌
            Result<Boolean> validationResult = validateToken(token);
            if (!validationResult.getData()) {
                return Result.error(401, "原令牌无效，无法刷新");
            }

            // 解析原令牌获取手机号
            String phone = getPhoneFromToken(token);
            if (phone == null) {
                return Result.error(401, "无法从令牌中获取手机号");
            }

            // 生成新令牌
            return generateToken(phone);

        } catch (Exception e) {
            return Result.error(500, "令牌刷新失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isTokenExpiringSoon(String token) {
        try {
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);

            Claims claims = claimsJws.getBody();
            Date expiration = claims.getExpiration();
            Date now = new Date();

            // 计算剩余时间
            long timeLeft = expiration.getTime() - now.getTime();

            // 如果剩余时间小于刷新阈值，则认为即将过期
            return timeLeft > 0 && timeLeft <= refreshThreshold;

        } catch (Exception e) {
            // 如果解析失败，认为令牌无效，不需要刷新
            return false;
        }
    }

    @Override
    public TokenCheckResponse checkToken(String token) {
        TokenCheckResponse response = new TokenCheckResponse();

        try {
            if (token == null || token.trim().isEmpty()) {
                response.setValid(false);
                response.setExpiringSoon(false);
                response.setMessage("令牌为空");
                return response;
            }

            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);

            Claims claims = claimsJws.getBody();
            Date expiration = claims.getExpiration();
            Date issuedAt = claims.getIssuedAt();
            Date now = new Date();

            // 检查是否过期
            if (expiration.before(now)) {
                response.setValid(false);
                response.setExpiringSoon(false);
                response.setMessage("令牌已过期");
                return response;
            }

            // 检查是否即将过期
            long timeLeft = expiration.getTime() - now.getTime();
            boolean expiringSoon = timeLeft <= refreshThreshold;

            response.setValid(true);
            response.setExpiringSoon(expiringSoon);
            response.setPhone(claims.getSubject());
            response.setIssuedAt(issuedAt);
            response.setExpiration(expiration);
            response.setMessage(expiringSoon ? "令牌有效，但即将过期" : "令牌有效");

            return response;

        } catch (ExpiredJwtException e) {
            response.setValid(false);
            response.setExpiringSoon(false);
            response.setMessage("令牌已过期");
            return response;
        } catch (SignatureException e) {
            response.setValid(false);
            response.setExpiringSoon(false);
            response.setMessage("令牌签名无效");
            return response;
        } catch (MalformedJwtException e) {
            response.setValid(false);
            response.setExpiringSoon(false);
            response.setMessage("令牌格式错误");
            return response;
        } catch (Exception e) {
            response.setValid(false);
            response.setExpiringSoon(false);
            response.setMessage("令牌验证失败: " + e.getMessage());
            return response;
        }
    }

    @Override
    public String getPhoneFromToken(String token) {
        try {
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);

            return claimsJws.getBody().getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        if (phone == null) return false;
        // 简单的手机号格式验证：1开头，11位数字
        return phone.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 获取令牌的剩余有效时间（毫秒）
     */
    public long getTokenTimeLeft(String token) {
        try {
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);

            Date expiration = claimsJws.getBody().getExpiration();
            return expiration.getTime() - System.currentTimeMillis();
        } catch (Exception e) {
            return -1; // 令牌无效
        }
    }
}