package com.example.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Web全局配置：解决编码冲突、统一JSON消息转换
 */
@Configuration
public class WebEncodingConfig implements WebMvcConfigurer {

    /**
     * 配置String类型消息转换器（强制UTF-8）
     */
    @Bean
    public StringHttpMessageConverter stringHttpMessageConverter() {
        StringHttpMessageConverter converter = new StringHttpMessageConverter();
        // 强制设置请求/响应编码为UTF-8，覆盖默认编码
        converter.setDefaultCharset(StandardCharsets.UTF_8);
        return converter;
    }

    /**
     * 配置JSON消息转换器（强制UTF-8+优化Jackson配置）
     */
    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter() {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        // 设置JSON传输编码为UTF-8
        converter.setDefaultCharset(StandardCharsets.UTF_8);
        // 支持的媒体类型：覆盖默认，确保只处理JSON
        converter.setSupportedMediaTypes(List.of(
                org.springframework.http.MediaType.APPLICATION_JSON,
                org.springframework.http.MediaType.APPLICATION_JSON_UTF8
        ));
        return converter;
    }

    /**
     * 重写消息转换器配置，优先使用自定义的UTF-8转换器
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 清除默认转换器，避免编码冲突
        converters.clear();
        // 添加自定义String转换器
        converters.add(stringHttpMessageConverter());
        // 添加自定义JSON转换器
        converters.add(mappingJackson2HttpMessageConverter());
    }
}