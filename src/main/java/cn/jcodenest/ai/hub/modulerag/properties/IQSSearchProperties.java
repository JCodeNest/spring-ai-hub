package cn.jcodenest.ai.hub.modulerag.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * IQS 搜索属性
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Data
@ConfigurationProperties("spring.iqs.search")
public class IQSSearchProperties {

    /**
     * IQS 搜索 API 密钥
     * <a href="https://help.aliyun.com/document_detail/2872258.html?spm=a2c4g.11186623.0.0.60c2209678GSFX">创建并查看凭证</a>
     */
    private String apiKey;
}
