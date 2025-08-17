package cn.jcodenest.ai.hub.entity.dashscope;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * DashScope 模型
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@Data
public class DashScopeModel implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 模型名称
     */
    private String name;

    /**
     * 模型描述
     */
    private String description;
}
