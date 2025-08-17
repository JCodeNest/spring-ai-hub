package cn.jcodenest.ai.hub.modulerag.prompt;

import cn.hutool.core.collection.CollectionUtil;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.N;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.generation.augmentation.QueryAugmenter;
import org.springframework.ai.rag.util.PromptAssert;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 自定义上下文查询增强器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class CustomContextQueryAugmenter implements QueryAugmenter {

    /**
     * 默认提示模版
     */
    private static final PromptTemplate DEFAULT_PROMPT_TEMPLATE = new PromptTemplate(
            """
            以下是上下文信息：
    
            {{context}}
    
            在没有任何先验知识的前提下，仅根据以上上下文信息回答问题。
    
            请遵循以下规则：
    
            1. 如果答案不在上下文中，请直接回答 “我不知道”；
            2. 避免使用类似 “根据上下文...” 或 “提供的信息...” 的表述。
    
            问题: {query}
    
            回答:
            """
    );

    /**
     * 默认空提示模版
     */
    private static final PromptTemplate DEFAULT_EMPTY_PROMPT_TEMPLATE = new PromptTemplate(
            """
            用户的问题超出了你的知识库范围。
            请礼貌地告知用户你无法回答该问题。
            """
    );

    /**
     * 默认允许空提示
     */
    private static final boolean DEFAULT_ALLOW_EMPTY_PROMPT = false;

    /**
     * 提示模版
     */
    private final PromptTemplate promptTemplate;

    /**
     * 空提示模版
     */
    private final PromptTemplate emptyPromptTemplate;

    /**
     * 是否允许空上下文
     */
    private final boolean allowEmptyContext;

    /**
     * 构造函数
     *
     * @param promptTemplate     提示模版
     * @param emptyPromptTemplate 空提示模版
     * @param allowEmptyContext   是否允许空上下文
     */
    public CustomContextQueryAugmenter(
            @Nullable PromptTemplate promptTemplate,
            @Nullable PromptTemplate emptyPromptTemplate,
            @Nullable Boolean allowEmptyContext
    ) {
        // 设置提示模版
        this.promptTemplate = promptTemplate != null ? promptTemplate : DEFAULT_PROMPT_TEMPLATE;
        this.emptyPromptTemplate = emptyPromptTemplate != null ? emptyPromptTemplate : DEFAULT_EMPTY_PROMPT_TEMPLATE;
        this.allowEmptyContext = allowEmptyContext != null ? allowEmptyContext : DEFAULT_ALLOW_EMPTY_PROMPT;

        // 检查提示模版是否包含必须的占位符
        PromptAssert.templateHasRequiredPlaceholders(this.promptTemplate, "query", "context");
    }

    /**
     * 增强查询
     *
     * @param query       查询
     * @param documents   文档
     * @return            增强后的查询
     */
    @Override
    public Query augment(Query query, List<Document> documents) {
        Assert.notNull(query, "查询不能为空");
        Assert.notNull(documents, "文档不能为空");
        log.debug("增强查询：{}", query);

        if (CollectionUtil.isEmpty(documents)) {
            log.debug("没有找到相关文档，使用空上下文增强查询");
            return augmentQueryWhenEmptyContext(query);
        }

        log.debug("找到相关文档，使用上下文增强查询");

        // 1. 从 Document 中提取内容
        AtomicInteger idCounter = new AtomicInteger(1);
        String documentContext = documents.stream()
                .map(document -> {
                    String text = document.getText();
                    return "[[" + (idCounter.getAndIncrement()) + "]]" + text;
                })
                .collect(Collectors.joining("\n-----------------------------------------------\n"));

        // 2. 定义 Prompt 参数
        Map<String, Object> promptParameters = Map.of(
                "query", query.text(),
                "context", documentContext
        );

        // 3. 通过 Document Content 增强用户 Prompt
        return new Query(this.promptTemplate.render(promptParameters));
    }

    /**
     * 当上下文为空时增强查询
     *
     * @param query 查询
     * @return      增强后的查询
     */
    private Query augmentQueryWhenEmptyContext(Query query) {
        if (this.allowEmptyContext) {
            log.debug("允许空上下文，返回原始查询");
            return query;
        }

        log.debug("不允许上下文为空, 返回针对空上下文的特定查询");
        return new Query(this.emptyPromptTemplate.render());
    }

    /**
     * Builder 模式
     */
    @NoArgsConstructor
    public static final class Builder {

        /**
         * 提示模版
         */
        private PromptTemplate promptTemplate;

        /**
         * 空提示模版
         */
        private PromptTemplate emptyPromptTemplate;

        /**
         * 是否允许空上下文
         */
        private Boolean allowEmptyContext;

        /**
         * 设置提示模版
         *
         * @param promptTemplate 提示模版
         * @return Builder
         */
        public CustomContextQueryAugmenter.Builder withPromptTemplate(PromptTemplate promptTemplate) {
            this.promptTemplate = promptTemplate;
            return this;
        }

        /**
         * 设置空提示模版
         *
         * @param emptyPromptTemplate 空提示模版
         * @return Builder
         */
        public CustomContextQueryAugmenter.Builder withEmptyPromptTemplate(PromptTemplate emptyPromptTemplate) {
            this.emptyPromptTemplate = emptyPromptTemplate;
            return this;
        }

        /**
         * 设置是否允许空上下文
         *
         * @param allowEmptyContext 是否允许空上下文
         * @return Builder
         */
        public CustomContextQueryAugmenter.Builder withAllowEmptyContext(Boolean allowEmptyContext) {
            this.allowEmptyContext = allowEmptyContext;
            return this;
        }

        /**
         * 构建 CustomContextQueryAugmenter
         *
         * @return CustomContextQueryAugmenter
         */
        public CustomContextQueryAugmenter build() {
            return new CustomContextQueryAugmenter(promptTemplate, emptyPromptTemplate, allowEmptyContext);
        }
    }
}
