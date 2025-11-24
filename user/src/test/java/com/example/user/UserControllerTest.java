package com.example.user;

import com.example.user.common.Result;
import com.example.user.controller.UserController;
import com.example.user.dto.TokenRefreshDTO;
import com.example.user.dto.UserLoginDTO;
import com.example.user.dto.UserRegisterDTO;
import com.example.user.entity.User;
import com.example.user.service.AuthService;
import com.example.user.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false) // 禁用安全过滤器，专注于控制器测试
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // 用于JSON序列化

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    // 测试用户注册成功场景
    @Test
    void register_Success() throws Exception {
        // 准备测试数据
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setPhone("13800138000");
        registerDTO.setPassword("Password123");
        registerDTO.setUsername("testUser");

        // 模拟服务层返回
        when(userService.register(registerDTO)).thenReturn("注册成功的用户ID");

        // 执行测试并验证结果
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("注册成功"))
                .andExpect(jsonPath("$.data").value("注册成功的用户ID"));
    }

    // 测试用户注册失败场景（参数无效）
    @Test
    void register_InvalidParams() throws Exception {
        // 准备无效的测试数据（例如，手机号格式错误）
        UserRegisterDTO invalidDTO = new UserRegisterDTO();
        invalidDTO.setPhone("invalid-phone");
        invalidDTO.setPassword("123"); // 密码过短
        invalidDTO.setUsername(""); // 用户名空

        // 执行测试并验证结果（应该触发参数验证失败）
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    // 测试用户注册失败场景（业务异常）
    @Test
    void register_BusinessException() throws Exception {
        // 准备测试数据
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setPhone("13800138000");
        registerDTO.setPassword("Password123");
        registerDTO.setUsername("testUser");

        // 模拟服务层抛出异常
        when(userService.register(registerDTO))
                .thenThrow(new IllegalArgumentException("手机号已被注册"));

        // 执行测试并验证结果
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("手机号已被注册"));
    }

    // 测试用户登录成功场景
    @Test
    void login_Success() throws Exception {
        // 准备测试数据
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setPhone("13800138000");
        loginDTO.setPassword("Password123");

        // 模拟用户服务返回用户信息
        User mockUser = new User();
        mockUser.setPhone("13800138000");
        mockUser.setUsername("testUser");
        when(userService.login(loginDTO)).thenReturn(mockUser);

        // 模拟认证服务返回令牌
        when(authService.generateToken("13800138000"))
                .thenReturn(Result.success("valid-jwt-token"));

        // 执行测试并验证结果
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("登录成功"))
                .andExpect(jsonPath("$.data.phone").value("13800138000"))
                .andExpect(jsonPath("$.data.username").value("testUser"))
                .andExpect(jsonPath("$.data.token").value("valid-jwt-token"))
                .andExpect(jsonPath("$.data.expireTime").value(3600L));
    }

    // 测试用户登录失败场景（服务层抛出异常）
    @Test
    void login_Failure() throws Exception {
        // 准备测试数据
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setPhone("13800138000");
        loginDTO.setPassword("WrongPassword");

        // 模拟用户服务抛出异常
        when(userService.login(loginDTO))
                .thenThrow(new IllegalArgumentException("用户名或密码错误"));

        // 执行测试并验证结果
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
    }

    // 测试令牌刷新成功场景
    @Test
    void refreshToken_Success() throws Exception {
        // 准备测试数据
        TokenRefreshDTO refreshDTO = new TokenRefreshDTO();
        refreshDTO.setToken("old-valid-token");

        // 模拟认证服务返回新令牌
        when(authService.refreshToken("old-valid-token"))
                .thenReturn(Result.success("new-refreshed-token"));

        // 执行测试并验证结果
        mockMvc.perform(post("/users/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("令牌刷新成功"))
                .andExpect(jsonPath("$.data").value("new-refreshed-token"));
    }

    // 测试令牌刷新失败场景
    @Test
    void refreshToken_Failure() throws Exception {
        // 准备测试数据
        TokenRefreshDTO refreshDTO = new TokenRefreshDTO();
        refreshDTO.setToken("invalid-token");

        // 模拟认证服务返回失败结果
        when(authService.refreshToken("invalid-token"))
                .thenReturn(Result.error("令牌已过期"));

        // 执行测试并验证结果
        mockMvc.perform(post("/users/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("令牌刷新失败：令牌已过期"));
    }
}
