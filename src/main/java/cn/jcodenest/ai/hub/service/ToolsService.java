package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.entity.tools.ToolCallResp;
import cn.jcodenest.ai.hub.tools.ToolsInit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * AI工具调用编排服务
 * <p>
 * 该服务负责接收用户输入，与大语言模型（LLM）进行交互。
 * 如果LLM决定需要调用外部工具来完成任务，本服务将手动管理工具的执行、
 * 结果的收集，并将最终结果返回给LLM以生成最终的自然语言答复。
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
public class ToolsService {

    private final ChatClient chatClient;
    private final ToolCallingManager toolCallingManager;
    private final ToolsInit toolsInit;

    /**
     * 工具服务构造器
     *
     * @param toolsInit                工具初始化器，提供所有已注册的工具回调
     * @param toolCallingManager       Spring AI的工具调用管理器，用于执行工具
     * @param simpleLoggerAdvisor      简单日志记录器
     * @param messageChatMemoryAdvisor 消息聊天内存记录器
     * @param chatModel                聊天模型
     */
    public ToolsService(
            ToolsInit toolsInit,
            ToolCallingManager toolCallingManager,
            SimpleLoggerAdvisor simpleLoggerAdvisor,
            MessageChatMemoryAdvisor messageChatMemoryAdvisor,
            @Qualifier("openAiChatModel") ChatModel chatModel
    ) {
        this.toolsInit = toolsInit;
        this.toolCallingManager = toolCallingManager;
        this.chatClient = ChatClient.builder(chatModel)
                .defaultAdvisors(
                        simpleLoggerAdvisor
                        // 工具调用暂时感觉不需要内存记录...
                        //,messageChatMemoryAdvisor
                ).build();
    }

    /**
     * 处理用户输入，并根据需要调用工具的核心方法
     *
     * @param prompt 用户的输入文本
     * @return 包含工具调用详细信息和最终结果的响应对象
     */
    public ToolCallResp chat(String prompt) {
        // 1. 配置聊天选项，启用工具调用并设置为手动执行模
        ChatOptions chatOptions = ToolCallingChatOptions.builder()
                // 注册所有可用工具
                .toolCallbacks(toolsInit.getTools())
                // 关键：关闭内部自动执行，改为手动控制
                .internalToolExecutionEnabled(false)
                .build();
        Prompt userPrompt = new Prompt(prompt, chatOptions);

        // 2. 第一次调用LLM，让模型判断是否需要使用工具
        ChatResponse response = chatClient.prompt(userPrompt)
                .call()
                .chatResponse();

        log.debug("ChatResponse: {}", response);
        Objects.requireNonNull(response, "The response from ChatClient should not be null.");

        // 从LLM的响应中提取工具调用请求
        List<AssistantMessage.ToolCall> toolCalls = response.getResult().getOutput().getToolCalls();
        log.debug("ToolCalls: {}", toolCalls);

        // 获取LLM的直接文本输出（如果它在请求工具调用时也附带了文本）
        String responseByLlm = response.getResult().getOutput().getText();
        log.debug("Response by LLM: {}", responseByLlm);

        // 初始化工具调用响应对象
        var tcr = ToolCallResp.toolCallResp();

        // 3. 判断是否需要执行工具
        if (!toolCalls.isEmpty()) {
            // 标记工具开始执行，并记录相关信息
            tcr = ToolCallResp.startExecute(
                    responseByLlm,
                    toolCalls.get(0).name(),
                    toolCalls.get(0).arguments()
            );
            log.debug("Start ToolCallResp: {}", tcr);

            ToolExecutionResult toolExecutionResult = null;
            try {
                // 4. 手动执行工具调用
                toolExecutionResult = toolCallingManager.executeToolCalls(new Prompt(prompt, chatOptions), response);
                // 记录工具执行结束时间
                tcr.setToolEndTime(LocalDateTime.now());
            } catch (Exception e) {
                // 如果工具执行失败，记录错误信息并更新状态
                tcr.setStatus(ToolCallResp.ToolState.FAILURE);
                tcr.setErrorMessage(e.getMessage());
                tcr.setToolEndTime(LocalDateTime.now());
                tcr.setToolCostTime(Duration.between(tcr.getToolStartTime(), tcr.getToolEndTime()).toMillis());
                log.error("Error ToolCallResp: {}, msg: {}", tcr, e.getMessage());

                // 直接返回包含错误信息的响应，而不是抛出异常中断流程
                return tcr;
            }

            String llmCallResponse = "";

            // 5. 第二次调用LLM，将包含工具执行结果的完整对话历史发给LLM
            // LLM会根据工具结果生成最终的自然语言回答
            ChatResponse finalResponse = chatClient.prompt()
                    .messages(toolExecutionResult.conversationHistory())
                    .call()
                    .chatResponse();
            if (finalResponse != null) {
                llmCallResponse = finalResponse.getResult().getOutput().getText();
            }

            // 6. 工具执行成功，填充最终结果和耗时
            tcr.setStatus(ToolCallResp.ToolState.SUCCESS);
            tcr.setToolResult(llmCallResponse);
            tcr.setToolCostTime(Duration.between(tcr.getToolStartTime(), tcr.getToolEndTime()).toMillis());
            log.debug("End ToolCallResp: {}", tcr);
        } else {
            // 如果LLM没有请求调用工具，直接将它的回答作为结果
            log.debug("ToolCalls is empty, no tool execution needed.");
            tcr.setToolResult(responseByLlm);
            // 标记为成功，因为流程正常完成
            tcr.setStatus(ToolCallResp.ToolState.SUCCESS);
        }

        return tcr;
    }
}
