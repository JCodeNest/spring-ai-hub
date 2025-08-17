package cn.jcodenest.ai.hub.config;

import cn.jcodenest.ai.hub.enums.DashScopeModelEnum;
import cn.jcodenest.ai.hub.modulerag.preretrieval.query.expansion.MultiQueryExpander;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.preretrieval.query.expansion.QueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Web 搜索与 RAG (检索增强生成) 流程相关的配置类
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Configuration
public class WebSearchConfiguration {

// @see  <a href="https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html#_post_retrieval">...</a>
//    @Bean
//     public DashScopeDocumentRanker dashScopeDocumentRanker(RerankModel rerankModel) {
//      return new DashScopeDocumentRanker(rerankModel);
//	}

    /**
     * 创建查询转换器（QueryTransformer）Bean
     * <p>
     * <b>作用</b>: 在 RAG 流程中，此组件负责将用户的原始查询改写（Rewrite）成一个更适合
     * 目标搜索引擎（如此处的 "Web Search"）的查询。例如，将 "北京今天天气怎么样" 改写成
     * "北京 今日 天气预报"。这有助于提高检索的精确度。
     *
     * @param chatModel                 底层的聊天模型，用于执行改写任务
     * @param transformerPromptTemplate 用于指导模型如何改写查询的提示词模板
     * @return 配置好的 {@link RewriteQueryTransformer} 实例。
     */
    @Bean
    public QueryTransformer queryTransformer(
            @Qualifier("dashscopeChatModel") ChatModel chatModel,
            @Qualifier("transformerPromptTemplate") PromptTemplate transformerPromptTemplate) {

        // 构建一个专门用于查询改写的 ChatClient 实例
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultOptions(
                        // 使用通义千问 Plus 模型，该模型在理解和遵循指令方面表现出色，适合做查询改写
                        DashScopeChatOptions.builder()
                                .withModel(DashScopeModelEnum.QWEN_PLUS.getName())
                                .build()
                ).build();

        // 使用 Spring AI 提供的 RewriteQueryTransformer
        return RewriteQueryTransformer.builder()
                // 使用上面配置的 ChatClient
                .chatClientBuilder(chatClient.mutate())
                // 设置改写指令模板
                .promptTemplate(transformerPromptTemplate)
                // 告知模型，改写的查询将用于 "Web Search"
                .targetSearchSystem("Web Search")
                .build();
    }

    /**
     * 创建查询扩展器（QueryExpander）Bean
     * <p>
     * <b>作用</b>: 此组件将用户的单个查询扩展成多个相关的查询变体
     * 例如，将 "Spring AI RAG" 扩展为 "Spring AI 检索增强生成教程"、"如何使用 Spring AI 实现 RAG" 等
     * 这有助于从不同角度进行搜索，提高相关文档的召回率
     *
     * @param chatModel 底层的聊天模型，用于生成查询变体
     * @return 配置好的自定义 {@link MultiQueryExpander} 实例
     */
    @Bean
    public QueryExpander queryExpander(@Qualifier("dashscopeChatModel") ChatModel chatModel) {
        // 构建一个专门用于查询扩展的 ChatClient 实例
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultOptions(
                        // 同样使用通义千问 Plus 模型
                        DashScopeChatOptions.builder()
                                .withModel(DashScopeModelEnum.QWEN_PLUS.getName())
                                .build()
                ).build();

        // 使用我们自定义的 MultiQueryExpander
        return MultiQueryExpander.builder()
                .chatClientBuilder(chatClient.mutate())
                // 配置除了原始查询外，额外生成 2 个查询变体
                .numberOfQueries(2)
                .build();
    }
}
