package cn.jcodenest.ai.hub.controller;

import cn.jcodenest.ai.hub.annotation.UserIp;
import cn.jcodenest.ai.hub.entity.result.Result;
import cn.jcodenest.ai.hub.service.AudioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 音频服务控制器，提供音频与文本相互转换的接口
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Tag(name = "AudioController", description = "音频控制器 API")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AudioController {

    private final AudioService audioService;

    @UserIp
    @PostMapping("/audio2text")
    @Operation(summary = "DashScope 音频转写 (Speech-to-Text)")
    public Result<String> audioToText(@Validated @RequestParam("audio") MultipartFile audio) throws IOException {
        if (audio.isEmpty()) {
            return Result.failed("未提供音频文件");
        }

        String transcription = audioService.audio2text(audio);
        return Result.success(transcription);
    }

    /**
     * 将输入的文本转换为语音流
     * <p>
     * [解决方案]：此接口不再返回包含字节数组的 JSON，而是直接返回音频流。
     * 通过设置正确的 'Content-Type' (如 'audio/mpeg')，浏览器可以直接通过 <audio> 标签播放此接口返回的音频，
     * 或触发下载。解决 “浏览器API不好交互” 的根本问题。
     *
     * @param prompt 需要转换为语音的文本
     * @return 一个 ResponseEntity，其中包含音频数据的资源流和正确的HTTP头
     */

    @UserIp
    @GetMapping("/text2audio")
    @Operation(summary = "DashScope 语音合成 (Text-to-Speech)")
    public ResponseEntity<Resource> textToAudio(@Validated @RequestParam("prompt") String prompt) {
        if (!StringUtils.hasText(prompt)) {
            // 对于空输入，返回一个明确的客户端错误请求，而不是一个空的音频。
            return ResponseEntity.badRequest().body(new ByteArrayResource("Prompt cannot be empty.".getBytes()));
        }

        byte[] audioData = audioService.text2audio(prompt);
        if (audioData == null || audioData.length == 0) {
            log.warn("Generated audio data is empty for prompt: '{}'", prompt);
            // 如果服务返回空数据，返回一个表示无内容的响应
            return ResponseEntity.noContent().build();
        }

        // 将字节数组包装成 Spring 的 Resource 对象
        ByteArrayResource resource = new ByteArrayResource(audioData);

        // 构建HTTP响应
        return ResponseEntity.ok()
                // 设置 Content-Type，告知浏览器这是一个 MP3 音频流(DashScope 通常返回 MP3 格式)
                // 使用 APPLICATION_OCTET_STREAM_VALUE 作为通用二进制流类型也可以
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                // 设置 Content-Disposition 头，建议浏览器将文件保存为 "speech.mp3"
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"speech.mp3\"")
                // 设置 Content-Length，便于浏览器显示下载进度
                .contentLength(audioData.length)
                // 将音频资源放入响应体
                .body(resource);
    }
}
