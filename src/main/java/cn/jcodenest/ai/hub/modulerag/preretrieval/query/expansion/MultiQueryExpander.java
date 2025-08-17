package cn.jcodenest.ai.hub.modulerag.preretrieval.query.expansion;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.QueryExpander;
import org.springframework.ai.rag.util.PromptAssert;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 利用大语言模型（LLM）将单个用户查询扩展为多个变体的查询扩展器
 * <p>
 * 该扩展器的核心思想是：通过生成与原始查询意图相同但表述不同的多个查询，
 * 来提高在信息检索阶段召回相关文档的可能性。一种常见的 RAG (Retrieval-Augmented Generation) 优化技术
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class MultiQueryExpander implements QueryExpander {

    private final ChatClient chatClient;
    private final PromptTemplate promptTemplate;

    /**
     * 默认的提示词模板
     * 模板指示 LLM 扮演一个信息检索专家，为给定的原始查询生成指定数量的、不同角度的查询变体
     */
    private static final PromptTemplate DEFAULT_PROMPT_TEMPLATE = new PromptTemplate(
            """
                    你是一名信息检索和搜索优化方面的专家。
                    请针对给定查询生成 {number} 个不同版本的查询。
                    
                    每个变体都应从不同的角度或方面覆盖该主题，同时保持原始查询的核心意图。
                    其目标是拓宽搜索范围并提高找到相关信息的可能性。
                    
                    不要对查询进行解释或添加额外文本。
                    查询变体之间使用换行符分隔。
                    
                    原始查询: {query}
                    
                    查询变体:
                    """
    );

    /**
     * 默认设置：是否在最终的查询列表中包含原始查询, 默认为 true
     */
    private static final Boolean DEFAULT_INCLUDE_ORIGINAL = true;

    /**
     * 默认设置：要生成的查询变体的数量, 默认为 3 个
     */
    private static final Integer DEFAULT_NUMBER_OF_QUERIES = 3;

    /**
     * 标记是否应将原始查询包含在扩展后的查询列表中
     */
    private final boolean includeOriginal;

    /**
     * 希望 LLM 生成的查询变体的具体数量
     */
    private final int numberOfQueries;

    /**
     * 构造函数，通过 Builder 进行初始化
     *
     * @param chatClientBuilder 用于构建 ChatClient 的建造者，不能为空
     * @param promptTemplate    自定义的提示词模板，如果为 null，则使用默认模板
     * @param includeOriginal   是否包含原始查询，如果为 null，则使用默认值
     * @param numberOfQueries   要生成的查询数量，如果为 null，则使用默认值
     */
    public MultiQueryExpander(
            ChatClient.Builder chatClientBuilder,
            @Nullable PromptTemplate promptTemplate,
            @Nullable Boolean includeOriginal,
            @Nullable Integer numberOfQueries
    ) {

        Assert.notNull(chatClientBuilder, "ChatClient.Builder must not be null");

        this.chatClient = chatClientBuilder.build();
        this.promptTemplate = promptTemplate == null ? DEFAULT_PROMPT_TEMPLATE : promptTemplate;
        this.includeOriginal = includeOriginal == null ? DEFAULT_INCLUDE_ORIGINAL : includeOriginal;
        this.numberOfQueries = numberOfQueries == null ? DEFAULT_NUMBER_OF_QUERIES : numberOfQueries;

        // 校验提供的 PromptTemplate 是否包含了必要的占位符 "number" 和 "query"
        PromptAssert.templateHasRequiredPlaceholders(this.promptTemplate, "number", "query");
    }

    /**
     * 核心方法，接收一个查询并返回一个包含原始查询（可选）和多个生成变体的列表
     *
     * @param query 待扩展的原始用户查询，不能为空
     * @return 包含多个查询的列表。如果扩展失败，则只返回原始查询
     */
    @NotNull
    @Override
    public List<Query> expand(@Nullable Query query) {
        Assert.notNull(query, "Query must not be null");

        log.debug("正在为查询 '{}' 生成 {} 个查询变体...", query.text(), this.numberOfQueries);

        // 使用 ChatClient 调用 LLM 拿到查询变体
        String resp = this.chatClient.prompt()
                .user(user -> user.text(this.promptTemplate.getTemplate())
                        .param("number", this.numberOfQueries)
                        .param("query", query.text()))
                .call()
                .content();

        log.debug("从 ChatClient 收到的原始响应: {}", resp);

        // 如果 LLM 没有返回任何内容，直接返回原始查询
        if (Objects.isNull(resp)) {
            log.warn("ChatClient 未对查询 '{}' 返回任何内容。将仅返回原始查询。", query.text());
            return List.of(query);
        }

        // 解析响应：LLM 应返回以换行符分隔的查询列表
        List<String> queryVariants = Arrays.stream(resp.split("\n"))
                // 过滤掉空行
                .filter(StringUtils::hasText)
                .toList();

        // 如果解析后的变体为空，或数量不符合预期，则返回原始查询
        if (CollectionUtils.isEmpty(queryVariants) || this.numberOfQueries != queryVariants.size()) {
            log.warn("查询扩展结果不包含所请求的 {} 个变体 (实际得到 {})。查询: '{}'。将仅返回原始查询。",
                    this.numberOfQueries, queryVariants.size(), query.text());
            return List.of(query);
        }

        // 将字符串列表转换为 Query 对象列表
        // 使用 query.mutate() 可以创建一个新的 Query 对象，同时保留原始查询的元数据等信息
        List<Query> queries = queryVariants.stream()
                .filter(StringUtils::hasText)
                .map(queryText -> query.mutate().text(queryText).build())
                // 使用 ArrayList 以便后续添加元素
                .collect(Collectors.toCollection(ArrayList::new));

        // 根据配置决定是否将原始查询添加到列表的开头
        if (this.includeOriginal) {
            log.debug("将原始查询 '{}' 添加到扩展列表中。", query.text());
            queries.add(0, query);
        }

        log.debug("最终生成的查询列表: {}", queries);

        return queries;
    }

    /**
     * 提供一个静态工厂方法来获取建造者实例，简化对象的创建
     *
     * @return 一个新的 Builder 实例
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 建造者类，用于以链式调用的方式构建 {@link MultiQueryExpander} 对象
     */
    public static final class Builder {

        private ChatClient.Builder chatClientBuilder;
        private PromptTemplate promptTemplate;
        private Boolean includeOriginal;
        private Integer numberOfQueries;

        private Builder() {
        }

        /**
         * 设置用于与 LLM 通信的 ChatClient.Builder
         *
         * @param chatClientBuilder 必需的参数
         * @return 当前 Builder 实例，以支持链式调用
         */
        public Builder chatClientBuilder(ChatClient.Builder chatClientBuilder) {
            this.chatClientBuilder = chatClientBuilder;
            return this;
        }

        /**
         * 设置自定义的提示词模板
         *
         * @param promptTemplate 自定义的模板
         * @return 当前 Builder 实例
         */
        public Builder promptTemplate(PromptTemplate promptTemplate) {
            this.promptTemplate = promptTemplate;
            return this;
        }

        /**
         * 设置是否在结果中包含原始查询
         *
         * @param includeOriginal true 表示包含，false 表示不包含
         * @return 当前 Builder 实例
         */
        public Builder includeOriginal(Boolean includeOriginal) {
            this.includeOriginal = includeOriginal;
            return this;
        }

        /**
         * 设置要生成的查询变体的数量
         *
         * @param numberOfQueries 整数，表示数量
         * @return 当前 Builder 实例
         */
        public Builder numberOfQueries(Integer numberOfQueries) {
            this.numberOfQueries = numberOfQueries;
            return this;
        }

        /**
         * 根据当前 Builder 的配置构建并返回一个 {@link MultiQueryExpander} 实例
         *
         * @return 配置完成的 MultiQueryExpander 对象
         */
        public MultiQueryExpander build() {
            return new MultiQueryExpander(this.chatClientBuilder, this.promptTemplate, this.includeOriginal, this.numberOfQueries);
        }

    }
}
