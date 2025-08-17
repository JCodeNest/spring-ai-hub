package cn.jcodenest.ai.hub.config;

import com.alibaba.cloud.ai.memory.jdbc.MysqlChatMemoryRepository;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 应用配置
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Configuration
public class AppConfiguration {

    /**
     * 配置 MySQL 聊天内存
     *
     * @param jdbcTemplate JDBC 模板
     * @return 聊天内存
     */
    @Bean
    public ChatMemory mysqlChatMemory(JdbcTemplate jdbcTemplate) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(MysqlChatMemoryRepository.mysqlBuilder()
                        .jdbcTemplate(jdbcTemplate)
                        .build())
                .build();
    }

    /**
     * 配置简单日志记录顾问
     *
     * @return 简单日志记录顾问
     */
    @Bean
    public SimpleLoggerAdvisor simpleLoggerAdvisor() {
        return new SimpleLoggerAdvisor(100);
    }

    /**
     * 配置消息聊天内存顾问
     *
     * @param mysqlChatMemory MySQL 聊天内存
     * @return 消息聊天内存顾问
     */
    @Bean
    public MessageChatMemoryAdvisor messageChatMemoryAdvisor(ChatMemory mysqlChatMemory) {
        return MessageChatMemoryAdvisor.builder(mysqlChatMemory).build();
    }

    /**
     * 配置工具调用管理器
     *
     * @return 工具调用管理器
     */
    @Bean
    public ToolCallingManager toolCallingManager() {
        return ToolCallingManager.builder().build();
    }
}
