package cn.jcodenest.ai.hub.config.rag;

import cn.jcodenest.ai.hub.enums.VectorStoreTypeEnum;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.Map;
import java.util.Objects;

/**
 * 管理多个向量存储的委托类
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
public class VectorStoreDelegate {

    /**
     * 按类型存储不同的向量存储实现
     */
    private final Map<VectorStoreTypeEnum, VectorStore> vectorStores;

    /**
     * 如果找不到指定的向量存储，则使用默认的向量存储。
     */
    private final VectorStore defaultVectorStore;

    /**
     * 构造一个新的 VectorStoreDelegate
     *
     * @param vectorStores 包含可用向量存储的Map
     * @param defaultType  默认向量存储类型的枚举常量
     */
    public VectorStoreDelegate(Map<VectorStoreTypeEnum, VectorStore> vectorStores, VectorStoreTypeEnum defaultType) {
        this.vectorStores = vectorStores;
        this.defaultVectorStore = vectorStores.get(defaultType);
        // 确保默认的 VectorStore 不为空
        Objects.requireNonNull(this.defaultVectorStore, "The default VectorStore cannot be null.");
    }

    /**
     * 根据给定的类型检索向量存储
     *
     * @param vectorStoreType 要检索的向量存储的类型
     * @return 对应的VectorStore实例，如果未找到则返回默认实例
     */
    public VectorStore getVectorStore(VectorStoreTypeEnum vectorStoreType) {
        return vectorStores.getOrDefault(vectorStoreType, defaultVectorStore);
    }
}
