package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.annotation.UserIp;
import cn.jcodenest.ai.hub.service.RAGService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Tag(name = "RAGController", description = "RAG 控制器 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RAGController {

    private final RAGService ragService;

    @UserIp
    @GetMapping("/rag")
    @Operation(summary = "RAG 聊天", description = "根据提示词进行 RAG 聊天")
    public Flux<String> ragChat(
            HttpServletResponse response,
            @Validated @RequestParam("prompt") String prompt,
            @RequestHeader(value = "chatId", required = false, defaultValue = "spring-ai-hub-rag") String chatId
    ) {
        response.setCharacterEncoding("UTF-8");
        return ragService.ragChat(chatId, prompt);
    }
}
