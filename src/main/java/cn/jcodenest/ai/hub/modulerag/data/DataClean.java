package cn.jcodenest.ai.hub.modulerag.data;

import cn.jcodenest.ai.hub.entity.IQSSearchResponse;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URISyntaxException;
import java.util.*;

/**
 * 数据清理：过滤掉无用的数据并将其转换为 Spring AI 的 Document 对象
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Component
public class DataClean {

    private static final Map<Integer, String> WEBLINK_MAP = new HashMap<>();

    /**
     * 清理数据
     *
     * @param respData 搜索响应数据
     * @return 清理后的文档列表
     * @throws URISyntaxException URI语法异常
     */
    public List<Document> getData(IQSSearchResponse respData) throws URISyntaxException {
        List<Document> documents = new ArrayList<>();
        // 提取查询元数据
        Map<String, Object> metadata = getQueryMetadata(respData);

        // 遍历每个页面项
        for (int i = 0; i < respData.pageItems().size(); i++) {
            // 提取页面项元数据
            IQSSearchResponse.PageItem pageItem = respData.pageItems().get(i);
            Map<String, Object> pageItemMetadata = getPageItemMetadata(pageItem);

            // 正文太短的项目，跳过
            if (!StringUtils.hasText(pageItem.mainText()) || pageItem.mainText().length() < 10) {
                continue;
            }

            // 构建文档对象
            Document document = new Document.Builder()
                    // 添加元数据
                    .metadata(metadata)
                    .metadata(pageItemMetadata)
                    // 添加正文
                    .text(pageItem.mainText())
                    // 添加分数
                    .score(pageItem.rerankScore())
                    .build();

            // 记录链接
            if (Objects.nonNull(pageItem.link())) {
                WEBLINK_MAP.put(i + 1, pageItem.link());
            }

            // 添加到文档列表
            documents.add(document);
        }

        return documents;
    }

    /**
     * 获取链接
     *
     * @return 链接
     */
    public Map<Integer, String> getWebLink() {
        return WEBLINK_MAP;
    }

    /**
     * 限制结果数量
     *
     * @param documents 文档列表
     * @param minResults 最小结果数量
     * @return 限制后的文档列表
     */
    public List<Document> limitResults(List<Document> documents, int minResults) {
        int limit = Math.min(documents.size(), minResults);
        return documents.subList(0, limit);
    }

    /**
     * 获取查询元数据
     *
     * @param respData 搜索响应数据
     * @return 查询元数据
     */
    private Map<String, Object> getQueryMetadata(IQSSearchResponse respData) {
        HashMap<String, Object> docsMetadata = new HashMap<>();
        if (Objects.nonNull(respData.queryContext())) {
            docsMetadata.put("query", respData.queryContext().originalQuery().query());

            if (Objects.nonNull(respData.queryContext().originalQuery().timeRange())) {
                docsMetadata.put("timeRange", respData.queryContext().originalQuery().timeRange());
            }

            if (Objects.nonNull(respData.queryContext().originalQuery().timeRange())) {
                docsMetadata.put("filters", respData.queryContext().originalQuery().timeRange());
            }
        }

        return docsMetadata;
    }

    /**
     * 获取页面项元数据
     *
     * @param pageItem 页面项
     * @return 页面项元数据
     */
    private Map<String, Object> getPageItemMetadata(IQSSearchResponse.PageItem pageItem) {
        HashMap<String, Object> pageItemMetadata = new HashMap<>();

        if (Objects.nonNull(pageItem)) {
            // 主机名
            if (Objects.nonNull(pageItem.hostname())) {
                pageItemMetadata.put("hostname", pageItem.hostname());
            }
            // 标题
            if (Objects.nonNull(pageItem.title())) {
                pageItemMetadata.put("title", pageItem.title());
            }
            // Markdown文本
            if (Objects.nonNull(pageItem.markdownText())) {
                pageItemMetadata.put("markdownText", pageItem.markdownText());
            }
            // 链接
            if (Objects.nonNull(pageItem.link())) {
                pageItemMetadata.put("link", pageItem.link());
            }
            // 主要文本
            if (Objects.nonNull(pageItem.mainText())) {
                pageItemMetadata.put("mainText", pageItem.mainText());
            }
            // 重新排序分数
            if (Objects.nonNull(pageItem.rerankScore())) {
                pageItemMetadata.put("rerankScore", pageItem.rerankScore());
            }
            // 发布时间
            if (Objects.nonNull(pageItem.publishedTime())) {
                pageItemMetadata.put("publishedTime", pageItem.publishedTime());
            }
            // 摘要
            if (Objects.nonNull(pageItem.snippet())) {
                pageItemMetadata.put("snippet", pageItem.snippet());
            }
        }

        return pageItemMetadata;
    }
}
