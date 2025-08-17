package cn.jcodenest.ai.hub.entity.dashscope;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * DashScope 模型聚合
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@Data
public class DashScopeModels implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 模型列表
     * <p>
     * {@link DashScopeModel}
     */
    private List<DashScopeModel> dashScope;
}
