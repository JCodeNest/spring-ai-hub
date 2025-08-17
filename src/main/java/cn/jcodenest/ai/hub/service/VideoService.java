package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.exception.BaseException;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.extern.slf4j.Slf4j;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * 视频服务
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
public class VideoService {

    /**
     * 默认模型
     */
    private static final String DEFAULT_MODEL = "qwen-vl-max-latest";

    /**
     * 视频临时图片目录
     */
    private static final String TEMP_IMAGE_DIR = "temp-frames";

    /**
     * 从视频中提取的帧数
     */
    private static final int FRAMES_TO_EXTRACT = 10;

    private final ChatClient daschScopeChatClient;

    /**
     * 视频服务构造器
     *
     * @param chatModel 聊天模型
     */
    public VideoService(@Qualifier("dashscopeChatModel") ChatModel chatModel) {
        this.daschScopeChatClient = ChatClient
                .builder(chatModel)
                .build();
    }

    /**
     * 分析视频
     *
     * @param prompt    提示词
     * @param videoFile 视频文件
     * @return 分析结果
     */
    public String analyzeVideo(String prompt, MultipartFile videoFile) {
        // 1. 验证视频格式
        if (!isSupportedFormat(videoFile)) {
            throw new IllegalArgumentException("不支持的视频格式");
        }

        Path tempVideoPath = null;
        List<Path> framePaths = new ArrayList<>();

        try {
            // 2. 保存视频到临时文件
            tempVideoPath = Files.createTempFile(UUID.randomUUID().toString(), videoFile.getOriginalFilename());
            videoFile.transferTo(tempVideoPath);

            // 3. 从视频中提取帧
            framePaths = extractFrames(tempVideoPath);

            // 4. 准备AI分析所需的媒体列表
            List<Media> mediaList = framePaths.stream()
                    .map(FileSystemResource::new)
                    .map(resource -> new Media(MimeTypeUtils.IMAGE_PNG, resource))
                    .toList();

            // 5. 创建包含问题和帧图片的用户消息
            UserMessage message = UserMessage.builder()
                    .text(prompt)
                    .media(mediaList)
                    .metadata(new HashMap<>())
                    .build();

            // 6. 调用AI服务进行分析
            List<ChatResponse> response = daschScopeChatClient.prompt(
                            new Prompt(
                                    message,
                                    DashScopeChatOptions.builder()
                                            .withModel(DEFAULT_MODEL)
                                            .withMultiModel(true)
                                            .build()
                            ))
                    .stream()
                    .chatResponse()
                    .collectList()
                    .block();

            // 7. 处理并返回响应
            StringBuilder result = new StringBuilder();
            if (response != null) {
                for (ChatResponse chatResponse : response) {
                    String outputContent = chatResponse.getResult().getOutput().getText();
                    result.append(outputContent).append("\n");
                }
            }

            return result.toString();

        } catch (IOException e) {
            log.error("处理视频失败", e);
            throw new BaseException("处理视频失败", e);
        } finally {
            // 8. 清理临时文件
            cleanUpFiles(framePaths);
            if (tempVideoPath != null) {
                try {
                    Files.deleteIfExists(tempVideoPath);
                } catch (IOException e) {
                    log.warn("处理视频失败，删除临时文件失败: {}", tempVideoPath, e);
                }
            }
        }
    }

    /**
     * 验证视频格式
     *
     * @param file 视频文件
     * @return 是否支持
     */
    private boolean isSupportedFormat(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && (contentType.startsWith("video/mp4") || contentType.startsWith("video/quicktime"));
    }

    /**
     * 从视频中提取帧
     *
     * @param videoPath 视频文件路径
     * @return 帧文件路径列表
     * @throws IOException            如果发生I/O错误
     * @throws FrameGrabber.Exception 如果抓取帧时发生错误
     */
    private List<Path> extractFrames(Path videoPath) throws IOException {
        List<Path> framePaths = new ArrayList<>();

        // 初始化视频抓取器
        try (FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(videoPath.toFile());
             Java2DFrameConverter converter = new Java2DFrameConverter()) {
            // 启动视频抓取器
            grabber.start();

            // 创建临时目录（如果不存在）
            Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"), TEMP_IMAGE_DIR);
            if (!Files.exists(tempDir)) {
                Files.createDirectories(tempDir);
            }

            // 获取视频总帧数
            int totalFrames = grabber.getLengthInFrames();
            if (totalFrames < FRAMES_TO_EXTRACT) {
                log.warn("视频的帧数 ({}) 少于提取请求的帧数 ({})", totalFrames, FRAMES_TO_EXTRACT);
            }

            // 计算帧间隔
            int step = Math.max(1, totalFrames / FRAMES_TO_EXTRACT);

            // 初始化帧转换器
            for (int i = 0; i < FRAMES_TO_EXTRACT && (i * step) < totalFrames; i++) {
                grabber.setFrameNumber(i * step);
                Frame frame = grabber.grabImage();

                if (frame != null) {
                    BufferedImage image = converter.convert(frame);
                    if (image != null) {
                        // 只有当 frame 和 image 都有效时，才执行核心逻辑
                        Path outputPath = tempDir.resolve(UUID.randomUUID() + ".png");
                        ImageIO.write(image, "png", outputPath.toFile());
                        framePaths.add(outputPath);
                    }
                }
            }
        }

        return framePaths;
    }

    /**
     * 清理临时文件
     *
     * @param paths 临时文件路径列表
     */
    private void cleanUpFiles(List<Path> paths) {
        for (Path path : paths) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException e) {
                log.warn("无法删除临时帧文件: {}", path, e);
            }
        }
    }
}
