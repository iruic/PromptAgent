package com.example.user.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

    // 成功方法（无消息）
    public static <T> Result<T> success(T data) {
        return success("操作成功", data);
    }

    // 成功方法（带消息）
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    // 错误方法（只有错误码和消息）
    public static <T> Result<T> error(Integer code, String message) {
        return error(code, message, null);
    }

    // 错误方法（默认500错误码）
    public static <T> Result<T> error(String message) {
        return error(500, message, null);
    }

    // 通用错误方法（支持数据）
    public static <T> Result<T> error(Integer code, String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    public boolean isSuccess() {
        return code != null && code == 200;
    }
}