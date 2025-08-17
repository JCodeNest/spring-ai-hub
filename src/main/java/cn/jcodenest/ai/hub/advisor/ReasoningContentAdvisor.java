package cn.jcodenest.ai.hub.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * 推理内容顾问
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class ReasoningContentAdvisor implements BaseAdvisor {

    /**
     * 顾问执行顺序
     */
    private final int order;

    /**
     * 构造函数
     *
     * @param order 顾问执行顺序
     */
    public ReasoningContentAdvisor(Integer order) {
        this.order = order != null ? order : 0;
    }

    /**
     * 前置处理, 可以在请求发送前修改请求内容
     *
     * @param chatClientRequest 聊天客户端请求
     * @param advisorChain      顾问链
     * @return 聊天客户端请求
     */
    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        return chatClientRequest;
    }

    /**
     * 后置处理, 可以在响应接收后修改响应内容
     *
     * @param chatClientResponse 聊天客户端响应
     * @param advisorChain       顾问链
     * @return 聊天客户端响应
     */
    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        // 从聊天客户端响应中获取聊天响应对象
        ChatResponse chatResponse = chatClientResponse.chatResponse();
        // 如果聊天响应为空，直接返回原始响应，不做任何处理
        if (Objects.isNull(chatResponse)) {
            return chatClientResponse;
        }

        // 获取聊天响应中的所有生成结果列表
        List<Generation> chatResponseResults = chatResponse.getResults();
        // 从第一个生成结果的输出元数据中提取推理内容
        // reasoningContent 包含了AI模型的思考过程和推理步骤
        String reasoningContent = String.valueOf(chatResponseResults.get(0).getOutput().getMetadata().get("reasoningContent"));

        // 检查推理内容是否存在且不为空
        if (StringUtils.hasText(reasoningContent)) {
            // 遍历所有生成结果，为每个结果添加推理内容
            List<Generation> thinkGenerations = chatResponseResults.stream()
                    .map(generation -> {
                        // 获取当前生成结果的助手消息输出
                        AssistantMessage output = generation.getOutput();
                        // 创建新的助手消息，将推理内容包装在<think>标签中并添加到原始文本前面
                        // 这样用户可以看到AI的思考过程，提高透明度和可解释性
                        AssistantMessage thinkAssistantMessage = new AssistantMessage(
                                String.format("<think>%s</think>", reasoningContent) + output.getText(),
                                output.getMetadata(),
                                output.getToolCalls(),
                                output.getMedia()
                        );
                        // 使用新的助手消息创建新的生成结果，保持原有的元数据
                        return new Generation(thinkAssistantMessage, generation.getMetadata());
                    }).toList();

            // 基于原始聊天响应构建新的聊天响应，替换生成结果为包含推理内容的版本
            ChatResponse thinkChatResponse = ChatResponse.builder().from(chatResponse).generations(thinkGenerations).build();
            // 构建并返回包含推理内容的新聊天客户端响应
            return ChatClientResponse.builder().chatResponse(thinkChatResponse).build();
        }

        // 如果没有推理内容，直接返回原始响应
        return chatClientResponse;
    }

    /**
     * 获取顾问执行顺序
     *
     * @return 顾问执行顺序
     */
    @Override
    public int getOrder() {
        return this.order;
    }
}
