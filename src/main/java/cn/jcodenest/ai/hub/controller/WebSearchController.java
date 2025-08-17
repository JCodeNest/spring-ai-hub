package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.service.WebSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * Web 搜索控制器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Tag(name = "WebSearchController", description = "Web 搜索控制器 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class WebSearchController {

    private final WebSearchService webSearchService;

    @Operation(summary = "Web搜索", description = "根据用户输入的问题进行Web搜索")
    @PostMapping("/search")
    public Flux<String> search(HttpServletResponse response, @Validated @RequestBody String prompt) {
        response.setCharacterEncoding("UTF-8");
        return webSearchService.chat(prompt);
    }
}
