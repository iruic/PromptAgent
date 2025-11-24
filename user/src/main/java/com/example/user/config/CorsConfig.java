package com.example.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        // 1. 配置跨域
        CorsConfiguration config = new CorsConfiguration();
        // 允许所有域名访问
        config.addAllowedOriginPattern("*");
        // 允许跨域请求携带 Cookie（如果需要登录状态保持）
        config.setAllowCredentials(true);
        // 允许所有请求方法（GET/POST/PUT/DELETE 等）
        config.addAllowedMethod("*");
        // 允许所有请求头（如 Content-Type、Authorization 等）
        config.addAllowedHeader("*");
        // 预检请求的缓存时间（减少重复预检，单位：秒）
        config.setMaxAge(3600L);

        // 2. 配置拦截路径（所有接口都允许跨域）
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}