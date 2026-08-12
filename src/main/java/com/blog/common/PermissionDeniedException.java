package com.blog.common;

/**
 * 无权限异常
 * 由 GlobalExceptionHandler 统一转为 code=403 的响应
 */
public class PermissionDeniedException extends RuntimeException {

    public PermissionDeniedException(String message) {
        super(message);
    }

    public PermissionDeniedException(String message, Throwable cause) {
        super(message, cause);
    }
}
