package cn.jcodenest.ai.hub.entity.result;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 结果码枚举
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public enum ResultCode {

    SUCCESS(200, "success"),
    FAILED(500, "failed");

    /**
     * 结果码
     */
    private final int code;

    /**
     * 结果信息
     */
    private final String message;
}
