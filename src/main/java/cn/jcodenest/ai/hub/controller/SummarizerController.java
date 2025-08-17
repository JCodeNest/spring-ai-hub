package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.annotation.UserIp;
import cn.jcodenest.ai.hub.service.SummarizerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

/**
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Tag(name = "SummarizerController", description = "摘要控制器 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SummarizerController {

    private final SummarizerService summarizerService;

    @UserIp
    @PostMapping("/summarizer")
    @Operation(summary = "根据文件进行摘要", description = "根据文件进行摘要")
    public Flux<String> summary(
            HttpServletResponse response,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "url", required = false) String url
    ) {
        if (file == null && (url == null || url.isEmpty())) {
            return Flux.just("请上传文件或url");
        }

        response.setCharacterEncoding("UTF-8");
        return summarizerService.summary(file, url);
    }
}
