package com.example.user.exception;

import com.example.user.common.Result;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.extern.slf4j.Slf4j;
import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    // 处理业务异常
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED) // 匹配 code=401，显式设置HTTP 401
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(401, e.getMessage());
    }

    // 处理参数异常（主动抛的IllegalArgumentException）
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 匹配 code=400，显式设置HTTP 400
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("参数异常: {}", e.getMessage());
        return Result.error(400, e.getMessage());
    }

    // 处理其他异常（默认500）
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 显式设置HTTP 500
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(500, "系统繁忙，请稍后重试");
    }

    /**
     * 处理参数校验异常（@Valid触发的MethodArgumentNotValidException）
     * 1. 加@ResponseStatus显式设置HTTP 400
     * 2. 修复错误详情传递，把校验错误的字段和信息返回
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 关键：设置HTTP响应状态码为400
    public Result<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException e) {
        Map<String, String> errorDetailsMap = new HashMap<>();
        // 遍历所有校验错误，将「字段名-错误信息」存入Map
        e.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField(); // 错误字段（如phone、password）
            String errorMessage = error.getDefaultMessage(); // 错误信息（如“手机号格式不正确”）
            errorDetailsMap.put(fieldName, errorMessage);
        });
        log.warn("参数校验失败: {}", errorDetailsMap);

        // 修正：返回errorDetailsMap（而非空Map），并修改提示信息为“参数校验失败”
        return Result.error(400, "参数校验失败", errorDetailsMap);
    }
}