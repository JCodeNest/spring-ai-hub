package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.utils.FilesUtils;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.chat.MessageFormat;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.image.ImageGeneration;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;

import static com.alibaba.cloud.ai.dashscope.common.DashScopeApiConstants.MESSAGE_FORMAT;

/**
 * 图像服务
 * <p>
 * 该服务提供两大核心功能：
 * 1. <b>图像理解 (Image-to-Text)</b>: 接收用户上传的图片和相关问题，利用多模态模型进行分析和回答。
 * 2. <b>图像生成 (Text-to-Image)</b>: 根据用户的文本描述生成图片，并将结果直接输出到 HTTP 响应中。
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Service
public class ImageService {

    /**
     * 用于图像理解（图生文）的默认多模态模型：通义千问 VL Max
     */
    private static final String DEFAULT_TEXT2IMAGE_MODEL = "qwen-vl-max-latest";

    /**
     * 用于图像生成（文生图）的默认模型：通义万相 v2.1 Turbo
     */
    private static final String DEFAULT_IMAGE_MODEL = "wanx2.1-t2i-turbo";

    /**
     * Spring AI 图像模型客户端，专用于文生图
     */
    private final ImageModel imageModel;

    /**
     * Spring AI 聊天客户端，用于支持多模态的图文对话
     */
    private final ChatClient daschScopeChatClient;

    public ImageService(@Qualifier("dashscopeChatModel") ChatModel chatModel,
                        @Qualifier("dashScopeImageModel") ImageModel imageModel) {
        this.imageModel = imageModel;
        this.daschScopeChatClient = ChatClient.builder(chatModel).build();
    }

    /**
     * 图像理解（Image-to-Text）功能
     * 接收一个图像文件和一段文本提示，返回大模型对图像的分析和回答
     *
     * @param prompt 用户的文本问题，例如 "请描述一下这张图片"
     * @param file   用户上传的图像文件
     * @return 包含模型回答的 Flux<String>。注意：当前实现为一次性返回完整结果
     * @throws IOException 如果保存临时文件失败
     */
    public Flux<String> image2Text(String prompt, MultipartFile file) throws IOException {
        // 1. 将上传的文件保存到临时目录，以便后续处理
        String filePath = FilesUtils.saveTempFile(file, "/tmp/image/");

        // 2. 构建包含文本和图像的多模态 UserMessage
        UserMessage message = UserMessage.builder()
                .text(prompt)
                .media(new Media(MimeTypeUtils.IMAGE_PNG, new FileSystemResource(filePath)))
                // 关键：为 DashScope provider 设置特定的元数据，告知其这是一个图像消息
                .metadata(java.util.Map.of(MESSAGE_FORMAT, MessageFormat.IMAGE))
                .build();

        // 3. 调用多模态模型
        // 注意：尽管返回类型是 Flux，但 .collectList().block() 会阻塞直到收到所有响应
        // 这里是为了简化处理，将流式响应聚合成一个完整的列表
        List<ChatResponse> responseList = daschScopeChatClient.prompt(
                        new Prompt(
                                message,
                                DashScopeChatOptions.builder()
                                        .withModel(DEFAULT_TEXT2IMAGE_MODEL)
                                        .build())
                ).stream()
                .chatResponse()
                .collectList()
                .block();

        // 4. 从响应中提取并拼接文本结果
        String result = "";
        if (responseList != null) {
            result = responseList.stream()
                    .map(chatResponse -> chatResponse.getResult().getOutput().getText())
                    .collect(Collectors.joining());
        }

        return Flux.just(result);
    }

    /**
     * 文本生成图像（Text-to-Image）功能
     * 根据文本描述、分辨率和风格生成一张图片，并将其作为 PNG 图像直接写入 HttpServletResponse
     * <p>
     * <b>扩展提示</b>:
     * 可以基于此接口扩展更多参数（如种子、反向提示词等），调用不同模型来实现
     * 图像扩展、风格迁移、图像增强、智能抠图等高级功能
     * 阿里云文档参考：<a href="https://help.aliyun.com/zh/model-studio/developer-reference/text-to-image-v2-api-reference">...</a>
     *
     * @param prompt     图像的文本描述
     * @param resolution 图像分辨率，格式为 "宽*高"，例如 "1024*1024"
     * @param style      图像风格，例如 "油画", "动漫" 等
     * @param response   用于将生成的图像直接输出给客户端的 HttpServletResponse 对象
     */
    public void text2Image(String prompt, String resolution, String style, HttpServletResponse response) {
        // 1. 调用 ImageModel 生成图片
        ImageGeneration result = imageModel.call(
                new ImagePrompt(
                        prompt,
                        DashScopeImageOptions.builder()
                                .withModel(DEFAULT_IMAGE_MODEL)
                                .withWidth(Integer.parseInt(resolution.split("\\*")[0]))
                                .withHeight(Integer.parseInt(resolution.split("\\*")[1]))
                                .withStyle(style)
                                .build()
                )
        ).getResult();

        // 2. 模型返回的是一个包含图片临时 URL 的对象
        String imageUrl = result.getOutput().getUrl();

        // 3. 从该 URL 下载图片数据，并将其流式传输到客户端
        try {
            URL url = URI.create(imageUrl).toURL();
            try (InputStream in = url.openStream()) {
                // 设置响应头，允许在 img 标签中使用 data: URI 格式的图片
                response.setHeader("Content-Security-Policy", "img-src 'self' data:;");
                // 设置响应头，告知浏览器这是一个 PNG 图片
                response.setHeader("Content-Type", MediaType.IMAGE_PNG_VALUE);
                // 将图片字节流写入响应的输出流
                response.getOutputStream().write(in.readAllBytes());
                response.getOutputStream().flush();
            }
        } catch (IOException e) {
            log.error("从 URL [{}] 获取或写入图片流时发生错误: ", imageUrl, e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
