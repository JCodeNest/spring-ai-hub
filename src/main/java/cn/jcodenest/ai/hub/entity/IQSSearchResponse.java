package cn.jcodenest.ai.hub.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * IQS 搜索响应
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
public record IQSSearchResponse(
        // 搜索请求 ID
        @JsonProperty("requestId") String requestId,
        // 搜索结果
        @JsonProperty("pageItems") List<PageItem> pageItems,
        // 场景结果(假设 sceneItems 可以是任何类型)
        @JsonProperty("sceneItems") List<Object> sceneItems,
        // 搜索信息
        @JsonProperty("searchInformation") SearchInformation searchInformation,
        // 查询上下文
        @JsonProperty("queryContext") QueryContext queryContext,
        // 消费的积分
        @JsonProperty("costCredits") CostCredits costCredits
) {

    /**
     * 搜索结果项
     *
     * @param title          标题
     * @param link           链接
     * @param snippet        摘要
     * @param publishedTime  发布时间
     * @param mainText       主要文本
     * @param markdownText   Markdown 文本
     * @param images         图片列表
     * @param hostname       主机名
     * @param hostLogo       主机logo
     * @param summary        摘要
     * @param rerankScore    重新排序分数
     */
    public record PageItem(
            @JsonProperty("title") String title,
            @JsonProperty("link") String link,
            @JsonProperty("snippet") String snippet,
            @JsonProperty("publishedTime") String publishedTime,
            @JsonProperty("mainText") String mainText,
            @JsonProperty("markdownText") String markdownText,
            @JsonProperty("images") List<String> images,
            @JsonProperty("hostname") String hostname,
            @JsonProperty("hostLogo") String hostLogo,
            @JsonProperty("summary") String summary,
            @JsonProperty("rerankScore") Double rerankScore
    ) { }

    /**
     * 搜索信息
     *
     * @param searchTime 搜索时间
     */
    public record SearchInformation(
            @JsonProperty("searchTime") int searchTime
    ) { }

    /**
     * 查询上下文
     *
     * @param engineType    引擎类型
     * @param originalQuery 原始查询
     * @param rewrite       重写
     */
    public record QueryContext(
            @JsonProperty("engineType") String engineType,
            @JsonProperty("originalQuery") OriginalQuery originalQuery,
            @JsonProperty("rewrite") Rewrite rewrite
    ) { }

    /**
     * 原始查询
     *
     * @param query     查询
     * @param timeRange 时间范围
     */
    public record OriginalQuery(
            @JsonProperty("query") String query,
            @JsonProperty("timeRange") String timeRange
    ) { }

    /**
     * 重写
     *
     * @param enabled    是否启用
     * @param timeRange  时间范围(假设 timeRange 可以是任何类型)
     */
    public record Rewrite(
            @JsonProperty("enabled") boolean enabled,
            @JsonProperty("timeRange") Object timeRange
    ) { }

    /**
     * 消费的积分
     *
     * @param search      搜索积分
     * @param valueAdded  增值积分
     */
    public record CostCredits(
            @JsonProperty("search") Search search,
            @JsonProperty("valueAdded") ValueAdded valueAdded
    ) { }

    /**
     * 搜索积分
     *
     * @param genericTextSearch 通用文本搜索积分
     */
    public record Search(
            @JsonProperty("genericTextSearch") int genericTextSearch
    ) { }

    /**
     * 增值积分
     *
     * @param summary  摘要积分
     * @param advanced 高级积分
     */
    public record ValueAdded(
            @JsonProperty("summary") int summary,
            @JsonProperty("advanced") int advanced
    ) { }
}
