package com.blog.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 捕获无权限异常（返回 code=403）
     */
    @ExceptionHandler(PermissionDeniedException.class)
    public Result<Void> handlePermissionDenied(PermissionDeniedException e) {
        log.warn("无权限操作: {}", e.getMessage());
        return Result.error(403, e.getMessage());
    }

    /**
     * 捕获运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常: {}", e.getMessage(), e);
        return Result.error(buildMessage(e));
    }

    /**
     * 捕获所有异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常: ", e);
        return Result.error(buildMessage(e));
    }

    /**
     * 构建异常信息：优先返回 cause 的真实报错，便于排查数据库等问题
     */
    private String buildMessage(Throwable e) {
        if (e.getCause() != null) {
            return e.getCause().getMessage() != null
                    ? e.getCause().getMessage()
                    : e.getCause().toString();
        }
        return e.getMessage() != null ? e.getMessage() : "未知错误";
    }

}
