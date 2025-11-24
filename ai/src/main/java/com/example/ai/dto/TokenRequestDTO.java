package com.example.ai.dto;// com/example/ai/dto/TokenRequestDTO.java
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 通用令牌请求DTO（用于仅需token验证的接口）
 */
@Data
public class TokenRequestDTO {
    /**
     * 访问令牌（必填）
     */
    @NotBlank(message = "请求体中token字段不能为空")
    private String token;
    private String phone;
}