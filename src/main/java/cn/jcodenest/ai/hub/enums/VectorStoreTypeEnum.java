package cn.jcodenest.ai.hub.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 向量存储类型枚举
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public enum VectorStoreTypeEnum {

    SIMPLE("simple", "一个简单的内存中向量存储，主要用于测试或快速原型开发。"),
    ANALYTICDB("analyticdb", "阿里云 AnalyticDB 向量数据库"),
    QDRANT("qdrant", "一个为性能优化的开源向量相似性搜索引擎和向量数据库。"),
    REDIS("redis", "利用Redis的内存数据库能力和RediSearch模块进行向量存储和检索。"),
    MILVUS("milvus", "一个专为大规模向量相似性搜索而设计的开源云原生向量数据库。");

    /**
     * 用于程序化访问或配置的值，在 application-xxx.yml 中
     */
    private final String value;

    /**
     * 对向量存储的简要描述，可用于文档或UI提示
     */
    private final String description;

    /**
     * 根据 value 得到 VectorStoreTypeEnum
     *
     * @param value 向量存储类型值
     * @return 向量存储类型枚举
     */
    public static VectorStoreTypeEnum fromValue(String value) {
        for (VectorStoreTypeEnum vectorStoreTypeEnum : VectorStoreTypeEnum.values()) {
            if (vectorStoreTypeEnum.getValue().equals(value)) {
                return vectorStoreTypeEnum;
            }
        }
        return null;
    }
}
