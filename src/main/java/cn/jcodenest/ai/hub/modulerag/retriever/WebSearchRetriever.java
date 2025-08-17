package cn.jcodenest.ai.hub.modulerag.retriever;

import cn.jcodenest.ai.hub.entity.IQSSearchResponse;
import cn.jcodenest.ai.hub.exception.BaseException;
import cn.jcodenest.ai.hub.modulerag.core.IQSSearchEngine;
import cn.jcodenest.ai.hub.modulerag.data.DataClean;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.lang.Nullable;

import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;

/**
 * Web 搜索检索器 (spring-ai 从 0.8.0 版本开始不支持 DocumentRanker)
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class WebSearchRetriever implements DocumentRetriever {

    /**
     * 最大结果数
     */
    private final int maxResults;

    /**
     * 数据清理器
     */
    private final DataClean dataCleaner;

    /**
     * 搜索引擎
     */
    private final IQSSearchEngine searchEngine;

    /**
     * 构造函数
     *
     * @param builder 构建器
     */
    private WebSearchRetriever(Builder builder) {
        this.searchEngine = builder.searchEngine;
        this.maxResults = builder.maxResults;
        this.dataCleaner = builder.dataCleaner;
    }

    /**
     * 检索文档
     *
     * @param query 查询
     * @return 文档列表
     */
    @NotNull
    @Override
    public List<Document> retrieve(@Nullable Query query) {
        String queryText = Objects.requireNonNull(query, "查询参数不能为空").text();

        // IQS 搜索
        IQSSearchResponse searchResp;
        try {
            searchResp = searchEngine.search(queryText);
        } catch (JsonProcessingException e) {
            log.error("JSON处理异常: {}", e.getMessage());
            throw new BaseException("JSON处理异常: " + e.getMessage());
        }

        // 清洗数据
        List<Document> cleanerData;
        try {
            cleanerData = dataCleaner.getData(searchResp);
            log.debug("清洗后的数据: {}", cleanerData);
        } catch (URISyntaxException e) {
            log.error("URI语法异常: {}", e.getMessage());
            throw new BaseException("URI语法异常: " + e.getMessage());
        }

        // 返回结果，限制结果数量
        List<Document> documents = dataCleaner.limitResults(cleanerData, maxResults);

        log.debug("WebSearchRetriever#retrieve() document size: {}, raw documents: {}",
                documents.size(),
                documents.stream().map(Document::getId).toArray()
        );

        return documents;
    }

    /**
     * 获取 Builder
     *
     * @return Builder
     */
    public static WebSearchRetriever.Builder builder() {
        return new WebSearchRetriever.Builder();
    }

    /**
     * Builder 模式
     */
    public static final class Builder {

        /**
         * 搜索引擎
         */
        private IQSSearchEngine searchEngine;

        /**
         * 最大结果数
         */
        private int maxResults;

        /**
         * 数据清理器
         */
        private DataClean dataCleaner;

        /**
         * 设置搜索引擎
         *
         * @param searchEngine 搜索引擎
         * @return Builder
         */
        public WebSearchRetriever.Builder searchEngine(IQSSearchEngine searchEngine) {
            this.searchEngine = searchEngine;
            return this;
        }

        /**
         * 设置数据清理器
         *
         * @param dataCleaner 数据清理器
         * @return Builder
         */
        public WebSearchRetriever.Builder dataCleaner(DataClean dataCleaner) {
            this.dataCleaner = dataCleaner;
            return this;
        }

        /**
         * 设置最大结果数
         *
         * @param maxResults 最大结果数
         * @return Builder
         */
        public WebSearchRetriever.Builder maxResults(int maxResults) {
            this.maxResults = maxResults;
            return this;
        }

        /**
         * 构建 WebSearchRetriever
         *
         * @return WebSearchRetriever
         */
        public WebSearchRetriever build() {
            return new WebSearchRetriever(this);
        }
    }
}
