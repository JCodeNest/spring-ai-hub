package cn.jcodenest.ai.hub.exception;

import lombok.extern.slf4j.Slf4j;

/**
 * AI 异常
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@Slf4j
public class AIException extends RuntimeException {

    public AIException(String message) {
        super(message);
        log.error("AI 异常: {}", message);
    }

    public AIException(String message, Throwable cause) {
        super(message, cause);
        log.error("AI 异常: {}", message, cause);
    }
}
