package cn.jcodenest.ai.hub.modulerag.properties;

import cn.jcodenest.ai.hub.enums.VectorStoreTypeEnum;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Data
@ConfigurationProperties(prefix = "jcode")
public class JCodeProperties {


    /**
     * 向量存储配置
     */
    private VectorStore vectorStore;

    /**
     * 向量存储配置内部类
     */
    @Data
    public static class VectorStore {

        /**
         * 向量存储是否开启
         */
        private boolean enable = false;

        /**
         * 向量存储类型
         * <p>
         * {@link VectorStoreTypeEnum}
         */
        private String type;
    }

}
