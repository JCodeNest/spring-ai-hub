package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.advisor.ReasoningContentAdvisor;
import cn.jcodenest.ai.hub.enums.DashScopeModelEnum;
import com.alibaba.cloud.ai.dashscope.api.DashScopeResponseFormat;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 聊天服务
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@Slf4j
@Service
public class ChatService {

    private final ChatClient chatClient;
    private final PromptTemplate deepThinkPromptTemplate;
    private final ReasoningContentAdvisor reasoningContentAdvisor;

    /**
     * 聊天服务 构造函数
     *
     * @param simpleLoggerAdvisor      简单日志顾问
     * @param messageChatMemoryAdvisor 消息聊天内存顾问
     * @param chatModel                聊天模型
     * @param systemPromptTemplate     系统提示模板
     * @param deepThinkPromptTemplate  深度思考提示模板
     */
    public ChatService(
            SimpleLoggerAdvisor simpleLoggerAdvisor,
            MessageChatMemoryAdvisor messageChatMemoryAdvisor,
            @Qualifier("dashscopeChatModel") ChatModel chatModel,
            @Qualifier("systemPromptTemplate") PromptTemplate systemPromptTemplate,
            @Qualifier("deepThinkPromptTemplate") PromptTemplate deepThinkPromptTemplate) {

        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(systemPromptTemplate.getTemplate())
                .defaultAdvisors(simpleLoggerAdvisor, messageChatMemoryAdvisor)
                .build();

        this.deepThinkPromptTemplate = deepThinkPromptTemplate;
        this.reasoningContentAdvisor = new ReasoningContentAdvisor(1);
    }

    /**
     * 发起聊天
     *
     * @param chatId 聊天 ID
     * @param model  模型名称
     * @param prompt 提示内容
     * @return 聊天响应内容
     */
    public Flux<String> chat(String chatId, String model, String prompt) {
        // 如果模型是 DeepSeek R1 则加入推理顾问
        if (DashScopeModelEnum.isDeepseekR1(model)) {
            chatClient.prompt().advisors(reasoningContentAdvisor);
        }

        // 构建运行时选项
        var runtimeOptions = DashScopeChatOptions.builder()
                // 设置模型
                .withModel(model)
                // 设置温度
                .withTemperature(0.8)
                // 设置响应格式, 文本格式
                .withResponseFormat(DashScopeResponseFormat.builder()
                        .type(DashScopeResponseFormat.Type.TEXT)
                        .build())
                .build();

        // 发起聊天
        return chatClient.prompt()
                // 设置运行时选项
                .options(runtimeOptions)
                // 设置用户提示
                .user(prompt)
                // 设置聊天内存，实现 “记住我” 效果
                .advisors(memoryAdvisor -> memoryAdvisor.param(ChatMemory.CONVERSATION_ID, chatId))
                // 流式输出
                .stream()
                // 提取内容
                .content();
    }

    /**
     * 发起深度思考聊天
     *
     * @param chatId 聊天 ID
     * @param model  模型名称
     * @param prompt 提示内容
     * @return 聊天响应内容
     */
    public Flux<String> deepThinkingChat(String chatId, String model, String prompt) {
        return chatClient.prompt()
                .options(DashScopeChatOptions.builder()
                        .withModel(model)
                        .withTemperature(0.8)
                        .withResponseFormat(DashScopeResponseFormat.builder()
                                .type(DashScopeResponseFormat.Type.TEXT)
                                .build()
                        ).build())
                // 通过深度思考系统提示模板告诉模型需要进行深度思考
                .system(deepThinkPromptTemplate.getTemplate())
                .user(prompt)
                .advisors(memoryAdvisor -> memoryAdvisor.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }
}
