package cn.jcodenest.ai.hub.modulerag.join;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.join.DocumentJoiner;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

import java.util.*;

/**
 * 文档连接器：将来自多个检索器的文档结果连接成一个单一列表的文档连接器
 * <p>
 * 通过扁平化和去重的方式，将多个查询（Query）检索到的文档列表（List<List<Document>>）合并。
 * 还包含一个选择逻辑，从所有查询结果中公平地选取总共约10个文档，以避免结果偏向于某个特定查询。
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class ConcatenationDocumentJoiner implements DocumentJoiner {

    /**
     * 总文档数量限制，每个查询结果中最多选择10个文档
     */
    private static final int TOTAL_DOCUMENT_LIMIT = 10;

    /**
     * 将多个查询的文档结果合并、去重并返回一个单一的文档列表
     *
     * @param documentsForQuery 映射，键是用户查询（Query），值是该查询对应的多组文档列表（List<List<Document>>）。
     * @return 经过连接、筛选和去重后的单一文档列表
     */
    @NotNull
    @Override
    public List<Document> join(@Nullable Map<Query, List<List<Document>>> documentsForQuery) {
        // 断言确保输入不为 null，且不包含 null 的键或值
        Assert.notNull(documentsForQuery, "documentsForQuery cannot be null");
        Assert.noNullElements(documentsForQuery.keySet(), "documentsForQuery cannot contain null keys");
        Assert.noNullElements(documentsForQuery.values(), "documentsForQuery cannot contain null values");

        // 步骤1：从所有查询结果中，按比例选择总共约10个文档
        Map<Query, List<List<Document>>> selectDocuments = selectDocuments(documentsForQuery);

        // 步骤2：使用 Set 来跟踪已见过的文档标识，用于去重
        Set<String> seen = new HashSet<>();

        // 步骤3：扁平化、过滤（去重）、并收集最终的文档列表
        return selectDocuments.values().stream()
                // 将 Map 的值（List<List<List<Document>>>）转换为流（Stream<List<List<Document>>>）
                // 再将每个 List<List<Document>> 扁平化为 Stream<List<Document>>
                .flatMap(List::stream)
                .flatMap(List::stream)
                // 核心去重逻辑
                .filter(doc -> {
                    // 提取当前文档的唯一标识键
                    List<String> keys = extractKeys(doc);

                    for (String key : keys) {
                        // 如果 seen 集合中已存在任一键，说明是重复文档
                        if (!seen.add(key)) {
                            log.info("发现重复文档，元数据: {}", doc.getMetadata());
                            // 返回 false，将此重复文档从流中过滤掉
                            return false;
                        }
                    }

                    // 所有键都是新的，不是重复文档
                    return true;
                })
                .toList();
    }

    /**
     * 从每个查询的文档结果中选择一部分文档，确保最终所选文档总数约为10个，并尽可能在查询间平均分配
     *
     * @param documentsForQuery 原始的、包含所有查询结果的映射
     * @return 一个新的映射，其中每个查询关联的文档列表是经过筛选后的子集
     */
    private Map<Query, List<List<Document>>> selectDocuments(Map<Query, List<List<Document>>> documentsForQuery) {
        Map<Query, List<List<Document>>> selectDocumentsForQuery = new HashMap<>();

        int numberOfQueries = documentsForQuery.size();
        if (Objects.equals(0, numberOfQueries)) {
            return selectDocumentsForQuery;
        }

        // --- 文档数量分配策略 ---
        // 基础数量：每个查询至少分配的文档数
        int baseCount = TOTAL_DOCUMENT_LIMIT / numberOfQueries;
        // 剩余数量：无法整除时，多出来的文档数，将依次分配给排在前面的查询
        int remainder = TOTAL_DOCUMENT_LIMIT % numberOfQueries;

        // 对查询进行排序，以确保每次运行时文档的分配顺序保持一致，使得分配结果是确定的
        List<Query> sortedQueries = new ArrayList<>(documentsForQuery.keySet());
        // 这里可以根据具体业务需求定义排序逻辑，例如按查询字符串排序
        // sortedQueries.sort(Comparator.comparing(Query::getQuery));

        for (int i = 0; i < numberOfQueries; i++) {
            Query query = sortedQueries.get(i);

            // 计算当前查询应选择的文档数量。排在前面的 'remainder' 个查询会额外获得一个名额
            int documentToSelect = baseCount + (i < remainder ? 1 : 0);
            List<List<Document>> originalDocuments = documentsForQuery.get(query);

            // 提取文档
            List<Document> selectedDocs = originalDocuments.stream()
                    // 将 List<List<Document>> 扁平化为 Stream<Document>
                    .flatMap(List::stream)
                    // 从流的开头取指定数量的文档
                    .limit(documentToSelect)
                    .toList();

            if (!selectedDocs.isEmpty()) {
                // 将选出的文档放入一个新的 List 中，以维持 Map 值的类型 <List<List<Document>>>
                selectDocumentsForQuery.put(query, Collections.singletonList(selectedDocs));
            }
        }

        return selectDocumentsForQuery;
    }

    /**
     * 从单个文档（Document）中提取用于去重的唯一标识键列表
     * <p>
     * 标识键包括：
     * 1. 文档的 ID
     * 2. 元数据中的 'source' 字段（如果存在）
     * 3. 元数据中的 'file_name' 字段（如果存在）
     *
     * @param document 需要提取标识键的文档对象
     * @return 包含一个或多个唯一标识字符串的列表
     */
    private List<String> extractKeys(Document document) {
        // 处理 document 可能为 null 的情况
        if (document == null) {
            return Collections.emptyList();
        }

        List<String> keys = new ArrayList<>();
        keys.add(document.getId());

        // Document.getMetadata() 保证返回非 null 的 Map，因此无需进行 null 检查
        Map<String, Object> metadata = document.getMetadata();

        Object src = metadata.get("source");
        if (src instanceof String) {
            keys.add("SOURCE:" + src);
        }

        Object fn = metadata.get("file_name");
        if (fn instanceof String) {
            keys.add("FILE_NAME:" + fn);
        }

        return keys;
    }
}
