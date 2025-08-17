package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.enums.DashScopeModelEnum;
import cn.jcodenest.ai.hub.exception.BaseException;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 摘要服务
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
public class SummarizerService {

    private final ChatClient chatClient;

    /**
     * 摘要服务 基于 Deepseek R1 模型
     *
     * @param simpleLoggerAdvisor       简单日志顾问
     * @param messageChatMemoryAdvisor  消息聊天内存顾问
     * @param chatModel                 聊天模型
     * @param docsSummaryPromptTemplate 文档摘要提示词模板
     */
    public SummarizerService(
            SimpleLoggerAdvisor simpleLoggerAdvisor,
            MessageChatMemoryAdvisor messageChatMemoryAdvisor,
            @Qualifier("dashscopeChatModel") ChatModel chatModel,
            @Qualifier("summarizerPromptTemplate") PromptTemplate docsSummaryPromptTemplate
    ) {
        this.chatClient = ChatClient.builder(chatModel)
                .defaultOptions(DashScopeChatOptions.builder()
                        .withModel(DashScopeModelEnum.DEEPSEEK_R1.getName()).build())
                .defaultSystem(docsSummaryPromptTemplate.getTemplate())
                .defaultAdvisors(
                        messageChatMemoryAdvisor,
                        simpleLoggerAdvisor
                ).build();
    }

    /**
     * 根据文件进行摘要
     *
     * @param file 文件
     * @param url  文件url
     * @return 摘要结果
     */
    public Flux<String> summary(MultipartFile file, String url) {
        String text = getText(url, file);
        if (!StringUtils.hasText(text)) {
            return Flux.error(new BaseException("文件内容为空"));
        }

        return chatClient.prompt()
                .user("Summarize the document")
                .user(text)
                .stream()
                .content();
    }

    /**
     * 根据文件url获取文件内容
     *
     * @param url  文件url(二选一)
     * @param file 文件(二选一)
     * @return 文件内容
     */
    private String getText(String url, MultipartFile file) {
        if (Objects.nonNull(file)) {
            log.debug("从 MultipartFile 读取文件内容...");

            List<Document> documents = new TikaDocumentReader(file.getResource()).get();
            return documents.stream()
                    .map(Document::getFormattedContent)
                    .collect(Collectors.joining("\n\n"));
        }

        if (StringUtils.hasText(url)) {
            log.debug("从 url 读取文件内容...");

            List<Document> documents = new TikaDocumentReader(url).get();
            return documents.stream()
                    .map(Document::getFormattedContent)
                    .collect(Collectors.joining("\n\n"));
        }

        log.warn("文件内容为空");
        return "";
    }
}
