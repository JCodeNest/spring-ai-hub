package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.annotation.UserIp;
import cn.jcodenest.ai.hub.entity.result.Result;
import cn.jcodenest.ai.hub.entity.tools.ToolCallResp;
import cn.jcodenest.ai.hub.service.ToolsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Tag(name = "ToolsController", description = "AI工具调用接口")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ToolsController {

    private final ToolsService functionService;

    @UserIp
    @GetMapping("/tool-call")
    @Operation(summary = "DashScope ToolCall Chat")
    public Result<ToolCallResp> chat(@Validated @RequestParam("prompt") String prompt) {
        return Result.success(functionService.chat(prompt));
    }
}
