package com.example.ai;

import com.example.ai.common.Result;
import com.example.ai.controller.AuthController;
import com.example.ai.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // 禁用安全过滤器，允许测试访问
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Test
    void generateToken_ShouldReturnToken() throws Exception {
        // 准备测试数据
        String phone = "13800138000";
        String expectedToken = "test-token-123456";

        // 模拟服务层返回
        when(authService.generateToken(phone)).thenReturn(Result.success(expectedToken));

        // 执行测试并验证结果
        mockMvc.perform(post("/auth/token")
                        .param("phone", phone)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(expectedToken));
    }

    @Test
    void generateToken_WithInvalidPhone_ShouldReturnError() throws Exception {
        // 准备测试数据
        String invalidPhone = "invalid-phone";

        // 模拟服务层返回错误
        when(authService.generateToken(invalidPhone)).thenReturn(Result.error("无效的手机号码"));

        // 执行测试并验证结果
        mockMvc.perform(post("/auth/token")
                        .param("phone", invalidPhone)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("无效的手机号码"));
    }

    @Test
    void validateToken_ValidToken_ShouldReturnTrue() throws Exception {
        // 准备测试数据
        String validToken = "valid-token-123";

        // 模拟服务层返回
        when(authService.validateToken(validToken)).thenReturn(Result.success(true));

        // 执行测试并验证结果
        mockMvc.perform(get("/auth/validate")
                        .param("token", validToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void validateToken_InvalidToken_ShouldReturnFalse() throws Exception {
        // 准备测试数据
        String invalidToken = "invalid-token-456";

        // 模拟服务层返回
        when(authService.validateToken(invalidToken)).thenReturn(Result.success(false));

        // 执行测试并验证结果
        mockMvc.perform(get("/auth/validate")
                        .param("token", invalidToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(false));
    }

    @Test
    void refreshToken_ValidToken_ShouldReturnNewToken() throws Exception {
        // 准备测试数据
        String oldToken = "old-token-123";
        String newToken = "new-token-456";

        // 模拟服务层返回
        when(authService.refreshToken(oldToken)).thenReturn(Result.success(newToken));

        // 执行测试并验证结果
        mockMvc.perform(post("/auth/refresh")
                        .param("token", oldToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(newToken));
    }

    @Test
    void refreshToken_ExpiredToken_ShouldReturnError() throws Exception {
        // 准备测试数据
        String expiredToken = "expired-token-789";

        // 模拟服务层返回错误
        when(authService.refreshToken(expiredToken)).thenReturn(Result.error("令牌已过期，无法刷新"));

        // 执行测试并验证结果
        mockMvc.perform(post("/auth/refresh")
                        .param("token", expiredToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("令牌已过期，无法刷新"));
    }
}
