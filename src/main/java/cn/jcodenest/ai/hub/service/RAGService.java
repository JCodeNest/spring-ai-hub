package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.config.rag.VectorStoreDelegate;
import cn.jcodenest.ai.hub.enums.VectorStoreTypeEnum;
import cn.jcodenest.ai.hub.modulerag.properties.JCodeProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * RAG 服务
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
public class RAGService {

    private final ChatClient chatClient;
    private final VectorStoreDelegate vectorStoreDelegate;
    private final JCodeProperties jCodeProperties;

    /**
     * RAG 服务
     *
     * @param jCodeProperties          配置属性
     * @param vectorStoreDelegate      向量存储代理
     * @param simpleLoggerAdvisor      简单日志顾问
     * @param messageChatMemoryAdvisor 消息聊天内存顾问
     * @param chatModel                聊天模型
     * @param systemPromptTemplate     系统提示模板
     */
    public RAGService(
            JCodeProperties jCodeProperties,
            VectorStoreDelegate vectorStoreDelegate,
            SimpleLoggerAdvisor simpleLoggerAdvisor,
            MessageChatMemoryAdvisor messageChatMemoryAdvisor,
            @Qualifier("dashscopeChatModel") ChatModel chatModel,
            @Qualifier("systemPromptTemplate") PromptTemplate systemPromptTemplate
    ) {
        this.jCodeProperties = jCodeProperties;
        this.vectorStoreDelegate = vectorStoreDelegate;
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(systemPromptTemplate.getTemplate())
                .defaultAdvisors(messageChatMemoryAdvisor, simpleLoggerAdvisor)
                .build();
    }

    /**
     * RAG 聊天
     *
     * @param chatId 聊天id
     * @param prompt 提示词
     * @return 聊天结果
     */
    public Flux<String> ragChat(String chatId, String prompt) {
        return chatClient.prompt()
                .user(prompt)
                // 顾问：消息聊天内存
                .advisors(memoryAdvisor ->
                        memoryAdvisor.param(ChatMemory.CONVERSATION_ID, chatId)
                )
                // 顾问：问题回答
                .advisors(
                        QuestionAnswerAdvisor
                                // 选择向量存储
                                .builder(vectorStoreDelegate.getVectorStore(
                                        VectorStoreTypeEnum.fromValue(jCodeProperties.getVectorStore().getType()))
                                )
                                // 搜索请求
                                .searchRequest(SearchRequest.builder()
                                        // 用于嵌入相似性比较的查询文本
                                        .query(prompt)
                                        // 相似度阈值，取值范围 [0, 1]，只有相似度得分高于此阈值的结果才会被返回，这里设置为 0.6
                                        .similarityThreshold(0.6d)
                                        // 需要返回的最相似结果的数量，默认为 4
                                        .topK(6)
                                        .build()
                                ).build()
                )
                .stream()
                .content();
    }
}
