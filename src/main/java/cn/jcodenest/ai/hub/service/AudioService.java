package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.exception.BaseException;
import com.alibaba.cloud.ai.dashscope.audio.DashScopeAudioTranscriptionOptions;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisModel;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisPrompt;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisResponse;
import com.alibaba.cloud.ai.dashscope.audio.transcription.AudioTranscriptionModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * 音频处理服务
 * <p>
 * 封装与底层 AI 模型（如阿里 DashScope）进行语音转文本和文本转语音的交互逻辑。
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AudioService {

    private final AudioTranscriptionModel transcriptionModel;
    private final SpeechSynthesisModel speechSynthesisModel;

    /**
     * 默认的语音转文本模型
     */
    private static final String DEFAULT_TRANSCRIPTION_MODEL = "sensevoice-v1";

    /**
     * 将文本转换为语音（Text-to-Speech）
     * <p>
     * [解决方案]：放弃响应式流处理逻辑
     * 摒弃了 CountDownLatch 阻塞的 anti-pattern，改用响应式操作符 `.collect()` 来正确地、非阻塞地收集流数据。
     * 最后使用 `.block()` 在方法返回前获取最终聚合的字节数组。
     *
     * @param prompt 需要合成语音的文本
     * @return 合成后的音频字节数组（通常为 MP3 格式）
     */
    public byte[] text2audio(String prompt) {
        // 1. 调用模型获取响应式流 Flux
        Flux<SpeechSynthesisResponse> responseFlux = speechSynthesisModel.stream(
                new SpeechSynthesisPrompt(prompt)
        );

        // 2. 使用响应式操作符处理流
        return responseFlux
                // .handle 操作符可以进行更复杂的转换，这里我们提取 ByteBuffer 并转换为 byte[]
                .handle((synthesisResponse, sink) -> {
                    ByteBuffer audioBuffer = synthesisResponse.getResult().getOutput().getAudio();
                    if (audioBuffer != null && audioBuffer.hasRemaining()) {
                        byte[] bytes = new byte[audioBuffer.remaining()];
                        audioBuffer.get(bytes);
                        // 将转换后的字节数组推向下游
                        sink.next(bytes);
                    }
                })
                .publishOn(Schedulers.boundedElastic())
                // .collect 用于将流中的所有元素（byte[] 块）聚合到一个可变容器中（这里是 ByteArrayOutputStream）
                .collect(
                        // 初始容器
                        ByteArrayOutputStream::new,
                        // 聚合逻辑：将每个 byte[] 块写入流
                        (bass, bytes) -> {
                            try {
                                bass.write((byte[]) bytes);
                            } catch (IOException e) {
                                // 在响应式流中，最好将受检异常包装为非受检异常
                                throw new BaseException("Failed to write audio chunk to output stream", e);
                            }
                        }
                )
                // .map 在聚合完成后，将最终的容器（ByteArrayOutputStream）转换为最终结果（byte[]）
                .map(ByteArrayOutputStream::toByteArray)
                // .block 在非响应式环境（如此处的同步方法）中，阻塞并等待最终结果
                .block();
    }

    /**
     * 将语音转换为文本（Speech-to-Text）
     * <p>
     * [解决方案]：优化文件处理方式
     * 不再将上传的 MultipartFile 保存到临时磁盘文件，而是直接使用 Spring 的 Resource 抽象
     * (`multipartFile.getResource()`)，将文件内容以流的形式直接传递给 AI 模型。
     * 这实现了 “零磁盘写入”，减少了 IO 开销，并避免了临时文件管理的复杂性。
     *
     * @param file 用户上传的音频文件
     * @return 识别出的文本字符串
     */
    public String audio2text(MultipartFile file) {
        try {
            log.debug("Starting transcription for file: {}, size: {} bytes", file.getOriginalFilename(), file.getSize());

            // 直接从 MultipartFile 获取 Resource，避免写入磁盘
            var audioResource = file.getResource();

            // 构建转写选项
            var transcriptionOptions = DashScopeAudioTranscriptionOptions.builder()
                    .withModel(DEFAULT_TRANSCRIPTION_MODEL)
                    .build();

            // 创建并调用转写模型
            var prompt = new AudioTranscriptionPrompt(audioResource, transcriptionOptions);
            var response = transcriptionModel.call(prompt);

            String output = response.getResult().getOutput();
            log.debug("Transcription successful for file: {}", file.getOriginalFilename());
            return output;
        } catch (Exception e) {
            log.error("Error during audio transcription for file: {}", file.getOriginalFilename(), e);
            // 抛出自定义异常，可由全局异常处理器捕获并返回友好的错误信息
            throw new BaseException("音频转写失败，请稍后重试。", e);
        }
    }
}
