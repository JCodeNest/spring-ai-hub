package cn.jcodenest.ai.hub.config.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * 向量存储初始化器
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class VectorStoreInitializer {

    public void init(VectorStore vectorStore) throws Exception {
        List<MarkdownDocumentReader> markdownDocumentReaderList = loadMarkdownDocuments();
        if (markdownDocumentReaderList.isEmpty()) {
            log.warn("当前运行目录下没有 Markdown 文件");
            return;
        }

        int size = 0;
        log.debug("开始加载 Markdown 文档到向量存储中...");
        for (MarkdownDocumentReader markdownDocumentReader : markdownDocumentReaderList) {
            // 使用 TokenTextSplitter 将 Markdown 文档分割为多个小块
            List<Document> documents = new TokenTextSplitter(
                    // chunkSize: 块大小 (以 Token 计)
                    // 控制分割后每个文本块的长度上限，以确保其大小不会超过后续嵌入模型（Embedding Model）的上下文窗口限制。
                    2000,
                    // minChunkSizeChars: 最小块大小 (以字符计)
                    // 防止产生过小的、几乎没有语义信息的文本块。当分割器按照某个分隔符（如句号）切分时，如果某个切片太短（例如只有一个词），这个参数可以强制它与前一个或后一个块合并，从而形成一个更有意义的文本单元。
                    1024,
                    // minChunkLengthToEmbed: 可嵌入的最小块长度 (以字符计)
                    // 这是一个后处理的过滤条件。即使一个块根据前面的规则成功生成，但如果它的内容太少（例如，只有几个停用词或无意义的符号），那么为它生成向量的意义不大。此参数可以过滤掉这些低质量的文本块，从而节省 API 调用成本并提高向量库的整体质量。
                    10,
                    // maxNumChunks: 最大块数量
                    // 这是一个安全限制，用于控制成本和资源使用。如果一个文档特别长，可能会被分割成成百上千个小块。通过设置这个参数，可以确保最多只处理前 maxNumChunks 个块，超出部分将被丢弃。这在处理海量或未知长度的文档时非常有用。
                    10000,
                    // keepSeparator: 是否保留分隔符
                    // true: 分隔符会被保留，并通常附加在它前面的那个文本块的末尾。例如，按换行符分割 "文本A\n文本B"，结果可能是 ["文本A\n", "文本B"]。这有助于在某种程度上保留原文的结构信息。
                    // false: 分隔符会被丢弃。上述例子会得到 ["文本A", "文本B"]。这是更常见的做法，因为分隔符本身通常不携带核心语义。
                    true
                    // 将 Markdown 文档转换为 Document 对象
            ).transform(markdownDocumentReader.get());

            // 统计文档块数量
            size += documents.size();

            // 拆分 documents 列表为最大 25 个元素的子列表, 每个子列表添加到向量存储中
            // Why: 每个子列表添加到向量存储中, 可以避免一次添加过多的文档, 导致向量存储性能下降
            for (int i = 0; i < documents.size(); i += 25) {
                int end = Math.min(i + 25, documents.size());
                List<Document> subList = documents.subList(i, end);
                vectorStore.add(subList);
            }
        }

        log.debug("加载 Markdown 文档到向量存储中完成，共加载 {} 个文档块", size);
    }

    /**
     * 加载 Markdown 文档(本地向量存储)
     *
     * @return MarkdownDocumentReader 列表
     * @throws IOException        加载 Markdown 文档时发生 IO 异常
     * @throws URISyntaxException 加载 Markdown 文档时发生 URI 语法异常
     */
    private List<MarkdownDocumentReader> loadMarkdownDocuments() throws IOException, URISyntaxException {
        List<MarkdownDocumentReader> readers;

        // 检查 jar 包当前运行目录是否存在 Markdown 文件
        Path currentDirPath = Paths.get(System.getProperty("user.dir"), "rag", "markdown");
        if (Files.exists(currentDirPath) && Files.isDirectory(currentDirPath)) {
            log.debug("当前运行目录存在 Markdown 文件目录，路径为：{}", currentDirPath);

            // 遍历目录下的所有 Markdown 文件
            try (Stream<Path> paths = Files.walk(currentDirPath)) {
                List<Path> markdownFiles = paths.filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".md"))
                        .toList();

                if (!markdownFiles.isEmpty()) {
                    log.debug("加载 {} 个 Markdown 文件，路径为：{}", markdownFiles.size(), markdownFiles);

                    // 将 Markdown 文件路径转换为 MarkdownDocumentReader 列表
                    readers = markdownFiles.stream()
                            .map(path -> {
                                String filePath = path.toAbsolutePath().toString();
                                return new MarkdownDocumentReader("file:" + filePath);
                            })
                            .toList();
                    return readers;
                } else {
                    log.warn("当前运行目录 {} 下没有 Markdown 文件", currentDirPath);
                }
            }
        } else {
            log.warn("当前运行目录 {} 下没有 Markdown 文件目录", currentDirPath);
        }

        // 如果当前运行目录下没有找到 Markdown 文件，则从资源目录 resource 下加载 Markdown 文件
        Path markdownDir = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource("rag/markdown")).toURI());
        log.debug("资源目录 resource 下 Markdown 文件目录，路径为：{}", markdownDir);

        // 遍历目录下的所有 Markdown 文件, 并将其转换为 MarkdownDocumentReader 列表
        try (Stream<Path> paths = Files.walk(markdownDir)) {
            readers = paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".md"))
                    .map(path -> {
                        String fileName = path.getFileName().toString();
                        String classpathPath = "classpath:rag/markdown/" + fileName;
                        return new MarkdownDocumentReader(classpathPath);
                    })
                    .toList();
        }

        return readers;
    }
}
