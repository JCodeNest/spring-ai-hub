package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.entity.result.Result;
import cn.jcodenest.ai.hub.service.BaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;

/**
 * 基础控制器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Tag(name = "BaseController", description = "基础控制器 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BaseController {

    private final BaseService baseService;

    @Operation(summary = "获取 DashScope 模型列表")
    @GetMapping("/dashscope/getModels")
    public Result<Set<Map<String, String>>> getDashScopeModels() {
        Set<Map<String, String>> dashScope = baseService.getDashScope();

        if (dashScope.isEmpty()) {
            return Result.failed("获取 DashScope 模型列表为空");
        }
        return Result.success(dashScope);
    }

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("ok");
    }
}
