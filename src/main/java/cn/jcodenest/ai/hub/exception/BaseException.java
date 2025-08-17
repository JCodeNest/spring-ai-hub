package cn.jcodenest.ai.hub.exception;

import lombok.extern.slf4j.Slf4j;

/**
 * 应用异常
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@Slf4j
public class BaseException extends RuntimeException {

    public BaseException(String message) {
        super(message);
        log.error("应用异常: {}", message);
    }

    public BaseException(String message, Throwable cause) {
        super(message, cause);
        log.error("应用异常: {}", message, cause);
    }
}
