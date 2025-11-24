package com.example.user;

import com.example.user.common.Result;
import com.example.user.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Test
    public void testGenerateAndValidateToken() {
        String phone = "13800138000";

        // 生成令牌
        Result<String> tokenResult = authService.generateToken(phone);
        assertThat(tokenResult.isSuccess()).isTrue();
        String token = tokenResult.getData();

        // 验证令牌
        Result<Boolean> validateResult = authService.validateToken(token);
        assertThat(validateResult.isSuccess()).isTrue();
        assertThat(validateResult.getData()).isTrue();

        // 提取手机号
        Result<String> phoneResult = authService.getPhoneFromToken(token);
        assertThat(phoneResult.isSuccess()).isTrue();
        assertThat(phoneResult.getData()).isEqualTo(phone);
    }

    @Test
    public void testInvalidToken() {
        Result<Boolean> validateResult = authService.validateToken("invalid.token.here");
        assertThat(validateResult.isSuccess()).isTrue();
        assertThat(validateResult.getData()).isFalse();
    }

    @Test
    public void testGetPhoneFromInvalidToken() {
        Result<String> phoneResult = authService.getPhoneFromToken("invalid.token.here");
        assertThat(phoneResult.isSuccess()).isFalse();
        assertThat(phoneResult.getMessage()).contains("无效的JWT令牌");
    }

    @Test
    public void testTokenExpiration() {
        String phone = "13800138000";

        // 生成令牌
        Result<String> tokenResult = authService.generateToken(phone);
        assertThat(tokenResult.isSuccess()).isTrue();
        String token = tokenResult.getData();

        // 获取过期时间
        Result<Date> expirationResult = authService.getExpirationDateFromToken(token);
        assertThat(expirationResult.isSuccess()).isTrue();
        assertThat(expirationResult.getData()).isAfter(new Date());

        // 检查是否即将过期
        Result<Boolean> expiringResult = authService.isTokenExpiringSoon(token);
        assertThat(expiringResult.isSuccess()).isTrue();
        assertThat(expiringResult.getData()).isFalse();

        // 获取剩余时间
        Result<Long> remainingTimeResult = authService.getRemainingTime(token);
        assertThat(remainingTimeResult.isSuccess()).isTrue();
        assertThat(remainingTimeResult.getData()).isGreaterThan(0);
    }

    @Test
    public void testRefreshToken() {
        String phone = "13800138000";

        // 生成原始令牌
        Result<String> tokenResult = authService.generateToken(phone);
        assertThat(tokenResult.isSuccess()).isTrue();
        String originalToken = tokenResult.getData();

        // 刷新令牌
        Result<String> refreshResult = authService.refreshToken(originalToken);
        assertThat(refreshResult.isSuccess()).isTrue();
        String refreshedToken = refreshResult.getData();

        // 验证新令牌
        Result<Boolean> validateResult = authService.validateToken(refreshedToken);
        assertThat(validateResult.isSuccess()).isTrue();
        assertThat(validateResult.getData()).isTrue();

        // 验证新令牌包含相同的手机号
        Result<String> phoneResult = authService.getPhoneFromToken(refreshedToken);
        assertThat(phoneResult.isSuccess()).isTrue();
        assertThat(phoneResult.getData()).isEqualTo(phone);

        // 验证新旧令牌不同
        assertThat(refreshedToken).isNotEqualTo(originalToken);
    }

    @Test
    public void testRefreshInvalidToken() {
        Result<String> refreshResult = authService.refreshToken("invalid.token.here");
        assertThat(refreshResult.isSuccess()).isFalse();
        assertThat(refreshResult.getMessage()).contains("无法刷新无效的令牌");
    }
}