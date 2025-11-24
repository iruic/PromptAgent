package com.example.ai.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * 与前端约定的JSON格式保持一致
 *
 * @param <T> 数据类型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 是否成功
     */
    private Boolean success;

    // 私有构造函数
    private Result() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = "操作成功";
        result.success = true;
        return result;
    }

    /**
     * 成功响应（带数据）
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = "操作成功";
        result.data = data;
        result.success = true;
        return result;
    }

    /**
     * 成功响应（自定义消息）
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = message;
        result.data = data;
        result.success = true;
        return result;
    }

    /**
     * 错误响应
     */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.code = 500;
        result.message = message;
        result.success = false;
        return result;
    }

    /**
     * 错误响应（自定义状态码）
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        result.success = false;
        return result;
    }

    /**
     * 错误响应（字符串状态码 + 布尔值数据）
     */
    public static <T> Result<T> error(String code, boolean data) {
        Result<T> result = new Result<>();
        try {
            result.code = Integer.parseInt(code);
        } catch (NumberFormatException e) {
            result.code = 500; // 如果转换失败，使用默认错误码
        }
        result.message = "操作失败";
        result.data = (T) Boolean.valueOf(data);
        result.success = false;
        return result;
    }

    /**
     * 错误响应（字符串状态码 + 长整型数据）
     */
    public static <T> Result<T> error(String code, long data) {
        Result<T> result = new Result<>();
        try {
            result.code = Integer.parseInt(code);
        } catch (NumberFormatException e) {
            result.code = 500; // 如果转换失败，使用默认错误码
        }
        result.message = "操作失败";
        result.data = (T) Long.valueOf(data);
        result.success = false;
        return result;
    }

    /**
     * 错误响应（字符串状态码 + 自定义消息）
     */
    public static <T> Result<T> error(String code, String message) {
        Result<T> result = new Result<>();
        try {
            result.code = Integer.parseInt(code);
        } catch (NumberFormatException e) {
            result.code = 500; // 如果转换失败，使用默认错误码
        }
        result.message = message;
        result.success = false;
        return result;
    }

    /**
     * 错误响应（字符串状态码 + 自定义消息 + 数据）
     */
    public static <T> Result<T> error(String code, String message, T data) {
        Result<T> result = new Result<>();
        try {
            result.code = Integer.parseInt(code);
        } catch (NumberFormatException e) {
            result.code = 500; // 如果转换失败，使用默认错误码
        }
        result.message = message;
        result.data = data;
        result.success = false;
        return result;
    }

    /**
     * 错误响应（带数据）
     */
    public static <T> Result<T> error(Integer code, String message, T data) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        result.data = data;
        result.success = false;
        return result;
    }

    /**
     * 通用响应创建方法
     */
    public static <T> Result<T> of(Integer code, String message, T data) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        result.data = data;
        result.success = code >= 200 && code < 300;
        return result;
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return Boolean.TRUE.equals(success);
    }

    /**
     * 便捷方法：创建未授权响应
     */
    public static <T> Result<T> unauthorized(String message) {
        return error(401, message);
    }

    /**
     * 便捷方法：创建禁止访问响应
     */
    public static <T> Result<T> forbidden(String message) {
        return error(403, message);
    }

    /**
     * 便捷方法：创建资源不存在响应
     */
    public static <T> Result<T> notFound(String message) {
        return error(404, message);
    }

    /**
     * 便捷方法：创建参数错误响应
     */
    public static <T> Result<T> badRequest(String message) {
        return error(400, message);
    }
}