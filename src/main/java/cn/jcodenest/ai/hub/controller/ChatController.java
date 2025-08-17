package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.annotation.UserIp;
import cn.jcodenest.ai.hub.exception.BaseException;
import cn.jcodenest.ai.hub.service.BaseService;
import cn.jcodenest.ai.hub.service.ChatService;
import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Set;

/**
 * 聊天控制器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Tag(name = "ChatController", description = "聊天控制器 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ChatController {

    private final ChatService chatService;
    private final BaseService baseService;

    @UserIp
    @PostMapping("/chat")
    @Operation(summary = "发起聊天")
    public Flux<String> chat(
            HttpServletResponse response,
            @Validated @RequestBody String prompt,
            @RequestHeader(value = "model", required = false) String model,
            @RequestHeader(value = "chatId", required = false, defaultValue = "spring-ai-hub-chat") String chatId
    ) {

        String validatedModel = validateAndGetModel(model);
        // 设置响应头编码为 UTF-8，避免中文乱码
        response.setCharacterEncoding("UTF-8");
        return chatService.chat(chatId, validatedModel, prompt);
    }

    @UserIp
    @PostMapping("/deep-thinking/chat")
    public Flux<String> deepThinkingChat(
            HttpServletResponse response,
            @Validated @RequestBody String prompt,
            @RequestHeader(value = "model", required = false) String model,
            @RequestHeader(value = "chatId", required = false, defaultValue = "spring-ai-hub-chat") String chatId
    ) {
        String validatedModel = validateAndGetModel(model);
        // 设置响应头编码为 UTF-8，避免中文乱码
        response.setCharacterEncoding("UTF-8");
        return chatService.deepThinkingChat(chatId, validatedModel, prompt);
    }

    /**
     * 验证并获取模型名称。
     * <p>
     * 如果传入的模型名称无效，则返回默认模型 "qwen-plus"。
     *
     * @param model 用户请求头中传入的模型名称
     * @return 经过验证或默认的模型名称
     */
    private String validateAndGetModel(String model) {
        // 检查用户是否传入了模型名称, 如果没有, 直接返回默认模型 "qwen-plus"
        if (!StringUtils.hasText(model)) {
            return DashScopeApi.ChatModel.QWEN_PLUS.getModel();
        }

        // 获取 DashScope 模型列表, 检查模型是否存在
        Set<Map<String, String>> dashScopes = baseService.getDashScope();
        // 检查模型是否存在
        boolean modelExists = dashScopes.stream()
                .anyMatch(map -> map.containsValue(model));

        if (!modelExists) {
            log.error("模型 {} 不存在", model);
            throw new BaseException("模型不存在");
        }

        return model;
    }
}
