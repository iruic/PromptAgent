package com.example.ai.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 密码加密器（保持不变）
    @Bean
    public PasswordEncoder passwordEncoder() {
        // NoOpPasswordEncoder 会直接返回原始密码，不做任何加密
        return NoOpPasswordEncoder.getInstance();
    }

    // 安全过滤链配置
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 测试/开发环境关闭 CSRF（避免拦截 POST 请求）
                .csrf(csrf -> csrf.disable())
                // 2. 放行登录、注册接口（不需要登录就能访问）
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers( "/chat/session/rename",
                                "/chat/session/delete","/chat/message",
                                "/chat/stream","/chat/session",
                                "/chat/sessions","/chat/history","/chat/token/check").permitAll()
                        // 其他接口必须登录才能访问
                        .anyRequest().authenticated()
                );
        return http.build();
    }
}