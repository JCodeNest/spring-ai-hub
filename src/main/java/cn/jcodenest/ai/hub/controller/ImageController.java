package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.annotation.UserIp;
import cn.jcodenest.ai.hub.entity.result.Result;
import cn.jcodenest.ai.hub.service.ImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

/**
 * 图像控制器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Tag(name = "ImageController", description = "图像控制器 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ImageController {

    /**
     * 默认图像风格
     */
    private static final String DEFAULT_IMAGE_STYLE = "摄影写实";

    private final ImageService imageService;

    @UserIp
    @PostMapping("/image2text")
    @Operation(summary = "DashScope 图像识别")
    public Flux<String> image2text(
            @Validated @RequestParam(value = "prompt", required = false, defaultValue = "请总结图片内容") String prompt,
            @Validated @RequestParam("image") MultipartFile image) {

        if (image.isEmpty()) {
            return Flux.just("请上传图片");
        }

        Flux<String> res;
        try {
            res = imageService.image2Text(prompt, image);
        } catch (Exception e) {
            log.error("图像识别失败", e);
            return Flux.just(e.getMessage());
        }

        return res;
    }

    @UserIp
    @GetMapping("/text2image")
    @Operation(summary = "DashScope 图像生成")
    public Result<Void> text2Image(
            HttpServletResponse response,
            @Validated @RequestParam("prompt") String prompt,
            @RequestParam(value = "style", required = false, defaultValue = DEFAULT_IMAGE_STYLE) String style,
            @RequestParam(value = "resolution", required = false, defaultValue = "1080*1080") String resolution) {

        imageService.text2Image(prompt, resolution, style, response);
        return Result.success();
    }
}
