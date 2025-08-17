package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.advisor.ReasoningContentAdvisor;
import cn.jcodenest.ai.hub.enums.DashScopeModelEnum;
import cn.jcodenest.ai.hub.modulerag.core.IQSSearchEngine;
import cn.jcodenest.ai.hub.modulerag.data.DataClean;
import cn.jcodenest.ai.hub.modulerag.join.ConcatenationDocumentJoiner;
import cn.jcodenest.ai.hub.modulerag.prompt.CustomContextQueryAugmenter;
import cn.jcodenest.ai.hub.modulerag.retriever.WebSearchRetriever;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.expansion.QueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * Web 搜索服务
 * <p>
 * 实现 RAG (检索增强生成) 聊天功能的核心, 整合了查询预处理（改写、扩展）、
 * 外部信息检索（通过 Web 搜索）、上下文增强和最终的大模型调用流程，提供基于最新网络信息的问答能力。
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Service
public class WebSearchService {

    private final DataClean dataCleaner;
    private final ChatClient chatClient;
    private final QueryExpander queryExpander;
    private final QueryTransformer queryTransformer;
    private final WebSearchRetriever webSearchRetriever;
    private final SimpleLoggerAdvisor simpleLoggerAdvisor;
    private final PromptTemplate queryArgumentPromptTemplate;
    private final ReasoningContentAdvisor reasoningContentAdvisor;

    /**
     * 默认 Web 搜索模型, DeepSeek-R1
     */
    private static final String DEFAULT_WEB_SEARCH_MODEL = DashScopeModelEnum.DEEPSEEK_R1.getName();

    public WebSearchService(
            DataClean dataCleaner,
            QueryExpander queryExpander,
            IQSSearchEngine searchEngine,
            QueryTransformer queryTransformer,
            SimpleLoggerAdvisor simpleLoggerAdvisor,
            @Qualifier("dashscopeChatModel") ChatModel chatModel,
            @Qualifier("queryArgumentPromptTemplate") PromptTemplate queryArgumentPromptTemplate
    ) {
        this.dataCleaner = dataCleaner;
        this.queryTransformer = queryTransformer;
        this.queryExpander = queryExpander;
        this.queryArgumentPromptTemplate = queryArgumentPromptTemplate;

        // 初始化自定义 Advisor，用于处理模型的思考过程输出
        this.reasoningContentAdvisor = new ReasoningContentAdvisor(1);

        // 构建核心的 ChatClient，用于与大模型进行最终的问答交互
        this.chatClient = ChatClient.builder(chatModel)
                .defaultOptions(
                        DashScopeChatOptions.builder()
                                // 指定最终生成答案的模型
                                .withModel(DEFAULT_WEB_SEARCH_MODEL)
                                // 开启流式增量输出，以实现打字机效果
                                .withIncrementalOutput(true)
                                .build()
                ).build();

        this.simpleLoggerAdvisor = simpleLoggerAdvisor;

        // 构建 Web 搜索检索器
        this.webSearchRetriever = WebSearchRetriever.builder()
                // 依赖注入的搜索引擎实现
                .searchEngine(searchEngine)
                // 依赖注入的数据清理工具
                .dataCleaner(dataCleaner)
                // 每次搜索最多返回2个结果
                .maxResults(2)
                .build();
    }

    /**
     * 对外暴露的聊天接口
     *
     * @param prompt 用户的输入问题
     * @return 流式响应的 Flux<String>
     */
    public Flux<String> chat(String prompt) {
        Map<Integer, String> webLink = dataCleaner.getWebLink();

        // 调用 ChatClient，并挂载多个 Advisor 来实现 RAG 流程
        return chatClient.prompt()
                .advisors(
                        // 核心：RAG 流程 Advisor
                        createRetrievalAugmentationAdvisor(),
                        // 自定义：处理思考过程
                        reasoningContentAdvisor,
                        // 内置：用于日志记录
                        simpleLoggerAdvisor
                ).user(prompt)
                .stream()
                .content()
                // 试验性，效果不好请注释此行
                .transform(contentStream -> embedLinks(contentStream, webLink));
    }

    /**
     * 创建并配置 RAG 流程的核心组件：RetrievalAugmentationAdvisor
     * <p>
     * Advisor 定义了在调用大模型之前的一系列自动化步骤，以增强上下文信息
     * <b>执行流程</b>:
     * 1. <b>Query Transformation</b>: 使用 {@link #queryTransformer} 改写用户查询
     * 2. <b>Query Expansion</b>: 使用 {@link #queryExpander} 将改写后的查询扩展为多个变体
     * 3. <b>Document Retrieval</b>: 使用 {@link #webSearchRetriever} 对每个查询变体执行 Web 搜索
     * 4. <b>Document Joining</b>: 使用 {@link ConcatenationDocumentJoiner} 将所有搜索结果合并去重
     * 5. <b>Query Augmentation</b>: 使用 {@link CustomContextQueryAugmenter} 将合并后的文档内容作为上下文，与原始问题组合成最终的提示词
     *
     * @return 配置好的 {@link RetrievalAugmentationAdvisor} 实例
     */
    private RetrievalAugmentationAdvisor createRetrievalAugmentationAdvisor() {
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(webSearchRetriever)
                .queryTransformers(queryTransformer)
                .queryAugmenter(
                        new CustomContextQueryAugmenter(
                                queryArgumentPromptTemplate,
                                null,
                                true)
                ).queryExpander(queryExpander)
                .documentJoiner(new ConcatenationDocumentJoiner())
                .build();
    }

    // --- 以下是实验性代码，用于在流式输出中将引用标记 [[1]] 替换为 Markdown 链接 ---
    // todo 效果不好，当前实现存在问题。
    // 主要挑战在于：流式输出时，一个完整的标记（如 "[[1]]"）可能会被分割到不同的数据块（chunk）中，
    // 例如，一个 chunk 以 "[[" 结尾，下一个 chunk 以 "1]]" 开头。
    // 当前的缓冲逻辑试图解决这个问题，但在复杂场景下可能不稳定。

    /**
     * (实验性) 尝试在流式数据中将引用标记（如 [[1]]）转换为 Markdown 链接
     *
     * @param contentStream 原始的、来自大模型的字符串流
     * @param webLink       一个包含引用编号到 URL 映射的 Map
     * @return 转换后的字符串流。
     */
    private Flux<String> embedLinks(Flux<String> contentStream, Map<Integer, String> webLink) {
        // 使用一个缓冲区来暂存跨数据块的、不完整的标记
        StringBuilder buffer = new StringBuilder();

        return contentStream.flatMap(chunk -> {
            // 当前 chunk 的输出
            StringBuilder output = new StringBuilder();
            int i = 0;

            while (i < chunk.length()) {
                char c = chunk.charAt(i);

                // 检测到标记的开始 "[["
                if (c == '[' && i + 1 < chunk.length() && chunk.charAt(i + 1) == '[') {
                    buffer.append("[[");
                    i += 2;
                    // 如果缓冲区已有内容，并且检测到标记的结束 "]]"
                } else if (!buffer.isEmpty() && c == ']' && i + 1 < chunk.length() && chunk.charAt(i + 1) == ']') {
                    buffer.append("]]");
                    // 拼成完整标记
                    String tag = buffer.toString();
                    // 解析标记并替换为链接
                    output.append(resolveLink(tag, webLink));
                    // 清空缓冲区
                    buffer.setLength(0);
                    i += 2;
                    // 如果缓冲区已有内容，说明正在接收标记的中间部分
                } else if (!buffer.isEmpty()) {
                    buffer.append(c);
                    i++;
                    // 普通文本，直接输出
                } else {
                    output.append(c);
                    i++;
                }
            }

            return Flux.just(output.toString());
        }).concatWith(Flux.defer(() -> {
            // 当所有流处理完毕后，如果缓冲区仍有残留（例如，一个未闭合的 "[[1"），则直接输出
            if (!buffer.isEmpty()) {
                return Flux.just(buffer.toString());
            }
            return Flux.empty();
        }));
    }

    /**
     * 解析一个完整的标记字符串（如 "[[1]]"），并从 webLink Map 中查找对应的 URL
     *
     * @param tag     完整的标记，如 "[[1]]"
     * @param webLink 引用编号到 URL 的映射
     * @return 格式化后的 Markdown 链接 "[1](http://...)"，如果无法解析则返回原始标记
     */
    private String resolveLink(String tag, Map<Integer, String> webLink) {
        if (tag.startsWith("[[") && tag.endsWith("]]")) {
            // 提取中间的数字
            String keyStr = tag.substring(2, tag.length() - 2);
            try {
                int key = Integer.parseInt(keyStr);
                if (webLink.containsKey(key)) {
                    // 构造成 Markdown 链接格式
                    return "[" + key + "](" + webLink.get(key) + ")";
                }
            } catch (NumberFormatException e) {
                // 如果中间不是有效数字，则不处理
                log.warn("无法解析引用标记中的数字: {}", tag);
            }
        }
        // 无法解析或未找到链接，返回原始标记
        return tag;
    }
}
