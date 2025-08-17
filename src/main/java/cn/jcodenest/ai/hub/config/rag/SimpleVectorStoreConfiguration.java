package cn.jcodenest.ai.hub.config.rag;

import cn.jcodenest.ai.hub.enums.VectorStoreTypeEnum;
import cn.jcodenest.ai.hub.modulerag.properties.JCodeProperties;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.EnumMap;
import java.util.Map;

/**
 * 简单向量存储配置 - 本地开发环境使用
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Configuration
public class SimpleVectorStoreConfiguration {

    /**
     * 初始化简单向量存储
     *
     * @param vectorStoreDelegate 向量存储委托类
     * @param jCodeProperties     配置属性类
     * @return 命令行运行器
     */
    @Bean
    CommandLineRunner ingestTermOfServiceToVectorStore(VectorStoreDelegate vectorStoreDelegate, JCodeProperties jCodeProperties) {
        return args -> {
            // 获取向量存储类型
            String vectorStoreType = jCodeProperties.getVectorStore().getType();
            VectorStoreTypeEnum vectorStoreTypeEnum = VectorStoreTypeEnum.fromValue(vectorStoreType);
            if (vectorStoreTypeEnum != VectorStoreTypeEnum.SIMPLE) {
                return;
            }

            // 初始化向量存储
            VectorStoreInitializer initializer = new VectorStoreInitializer();
            initializer.init(vectorStoreDelegate.getVectorStore(vectorStoreTypeEnum));
        };
    }

    /**
     * 配置简单向量存储
     *
     * @param embeddingModel 嵌入模型
     * @return 简单向量存储
     */
    @Bean
    public VectorStore simpleVectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    /**
     * 配置向量存储委托类
     *
     * @param simpleVectorStore     简单向量存储
     * @param analyticdbVectorStore 分析型数据库向量存储
     * @param redisVectorStore      Redis向量存储
     * @param qdrantVectorStore     Qdrant向量存储
     * @param milvusVectorStore     Milvus向量存储
     * @return 向量存储委托类
     */
    @Bean
    public VectorStoreDelegate vectorStoreDelegate(
            @Qualifier("simpleVectorStore") VectorStore simpleVectorStore,
            @Qualifier("analyticdbVectorStore") @Autowired(required = false) VectorStore analyticdbVectorStore,
            @Qualifier("redisVectorStore") @Autowired(required = false) VectorStore redisVectorStore,
            @Qualifier("qdrantVectorStore") @Autowired(required = false) VectorStore qdrantVectorStore,
            @Qualifier("milvusVectorStore") @Autowired(required = false) VectorStore milvusVectorStore
    ) {

        Map<VectorStoreTypeEnum, VectorStore> vectorStores = new EnumMap<>(VectorStoreTypeEnum.class);
        vectorStores.put(VectorStoreTypeEnum.SIMPLE, simpleVectorStore);

        if (analyticdbVectorStore != null) {
            vectorStores.put(VectorStoreTypeEnum.ANALYTICDB, analyticdbVectorStore);
        }
        if (redisVectorStore != null) {
            vectorStores.put(VectorStoreTypeEnum.REDIS, redisVectorStore);
        }
        if (qdrantVectorStore != null) {
            vectorStores.put(VectorStoreTypeEnum.QDRANT, qdrantVectorStore);
        }
        if (milvusVectorStore != null) {
            vectorStores.put(VectorStoreTypeEnum.MILVUS, milvusVectorStore);
        }

        return new VectorStoreDelegate(vectorStores, VectorStoreTypeEnum.SIMPLE);
    }
}
