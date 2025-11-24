package com.example.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 令牌刷新请求DTO
 * 标准化JSON请求格式：{"token":"旧JWT令牌"}
 */
@Data
@Schema(description = "令牌刷新请求参数")
public class TokenRefreshDTO {

    @NotBlank(message = "刷新令牌不能为空")
    @Schema(description = "待刷新的旧JWT令牌", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;
}