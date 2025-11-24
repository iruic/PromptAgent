package com.example.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;


import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册数据传输对象
 */
@Data
@Schema(description = "用户注册信息")
public class UserRegisterDTO {

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9][0-9]{9}$", message = "手机号格式不正确（需为11位有效手机号）")
    @Schema(description = "注册手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    @Size(max = 50, message = "用户名长度不能超过50个字符")
    @Pattern(regexp = "^$|[\\u4e00-\\u9fa5a-zA-Z0-9_]{2,50}$", message = "用户名仅支持中文、字母、数字和下划线（至少2个字符）")
    @Schema(description = "用户昵称（可为空，为空时自动生成user+手机号格式的用户名）",
            example = "张三",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    @Pattern(regexp = "^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,20}$",
            message = "密码必须包含数字和字母（不允许特殊字符）")
    @Schema(description = "登录密码（需包含数字和字母）", example = "Zhang321", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @NotBlank(message = "确认密码不能为空")
    @Schema(description = "确认密码（需与密码一致）", example = "Zhang321", requiredMode = Schema.RequiredMode.REQUIRED)
    private String confirmPassword;

    @Pattern(regexp = "^$|^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
            message = "邮箱格式不正确（如：xxx@example.com）")
    @Schema(description = "用户邮箱（可选，不为空时需符合格式）", example = "zhangsan@example.com")
    private String email;

    /**
     * 校验密码与确认密码是否一致
     */
    @AssertTrue(message = "两次输入的密码不一致")
    public boolean isPasswordConsistent() {
        if (password == null) {
            return confirmPassword == null;
        }
        return password.equals(confirmPassword);
    }

    /**
     * 获取最终用户名（为空时自动生成）
     * 注：实际业务中建议在Service层处理此逻辑
     */
    public String getFinalUsername() {
        if (username == null || username.trim().isEmpty()) {
            return "user" + phone;
        }
        return username;
    }
}
