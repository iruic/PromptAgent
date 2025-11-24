package com.example.user.config;

import com.example.user.interceptor.JwtAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final JwtAuthInterceptor jwtAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                // 拦截所有需要权限的接口（示例：/users/** 下除登录、注册、刷新令牌外的接口）
                .addPathPatterns("/users/info", "/users/update-password")
                // 排除公开接口（无需令牌即可访问）
                .excludePathPatterns("/users/login", "/users/register", "/users/refresh-token");
    }
}