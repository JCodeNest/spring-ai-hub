package cn.jcodenest.ai.hub.config;

import cn.jcodenest.ai.hub.modulerag.properties.JCodeProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Configuration
@EnableConfigurationProperties(JCodeProperties.class)
public class JCodeConfig {
}
