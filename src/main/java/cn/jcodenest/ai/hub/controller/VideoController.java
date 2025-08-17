package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.annotation.UserIp;
import cn.jcodenest.ai.hub.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import javax.validation.constraints.NotNull;

/**
 * 视频控制器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Tag(name = "VideoController", description = "视频控制器 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @UserIp
    @PostMapping("/video-qa")
    @Operation(summary = "视频问答")
    public Flux<String> videoQuestionAnswering(
            @Validated @RequestParam(value = "prompt", required = false, defaultValue = "请总结这个视频的主要内容") String prompt,
            @NotNull @RequestParam("video") MultipartFile video
    ) {
        if (video.isEmpty()) {
            return Flux.just("视频不能为空");
        }

        try {
            String analyzeVideo = videoService.analyzeVideo(prompt, video);
            return Flux.just(analyzeVideo);
        } catch (Exception e) {
            return Flux.just("视频分析失败", e.getMessage());
        }
    }

}
