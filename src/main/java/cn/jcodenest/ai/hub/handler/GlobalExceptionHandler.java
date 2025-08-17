package cn.jcodenest.ai.hub.handler;

import cn.jcodenest.ai.hub.entity.result.Result;
import cn.jcodenest.ai.hub.exception.AIException;
import cn.jcodenest.ai.hub.exception.BaseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 全局异常处理器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        return Result.failed("Invalid params: " + ex.getMessage());
    }

    @ExceptionHandler(AIException.class)
    public Result<String> handleAiExceptions(MethodArgumentNotValidException ex) {
        return Result.failed("AI Exception: " + ex.getMessage());
    }

    @ExceptionHandler(BaseException.class)
    public Result<String> handleBaseExceptions(MethodArgumentNotValidException ex) {
        return Result.failed("AI Hub Exception: " + ex.getMessage());
    }
}
