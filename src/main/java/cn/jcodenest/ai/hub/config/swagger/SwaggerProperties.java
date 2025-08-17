package cn.jcodenest.ai.hub.config.swagger;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Swagger 属性配置类
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Data
@ConfigurationProperties(prefix = "jcode.swagger")
public class SwaggerProperties {

    @NotEmpty(message = "标题不能为空")
    private String title;

    @NotEmpty(message = "描述不能为空")
    private String description;

    @NotEmpty(message = "作者不能为空")
    private String author;

    @NotEmpty(message = "版本不能为空")
    private String version;

    @NotEmpty(message = "扫描的 package 不能为空")
    private String url;

    @NotEmpty(message = "扫描的 email 不能为空")
    private String email;

    @NotEmpty(message = "扫描的 license 不能为空")
    private String license;

    @NotEmpty(message = "扫描的 license-url 不能为空")
    private String licenseUrl;
}
