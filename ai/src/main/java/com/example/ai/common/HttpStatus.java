package com.example.ai.common;

/**
 * 常用HTTP状态码常量
 */
public class HttpStatus {
    public static final int SUCCESS = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int INTERNAL_SERVER_ERROR = 500;

    private HttpStatus() {
        // 防止实例化
    }
}