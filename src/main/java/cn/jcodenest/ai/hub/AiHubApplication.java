package cn.jcodenest.ai.hub;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

/**
 * 启动类
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/13
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@Slf4j
@SpringBootApplication
public class AiHubApplication implements CommandLineRunner {

    @Resource
    private Environment environment;

    public static void main(String[] args) {
        SpringApplication.run(AiHubApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("AiHubApplication 启动成功");

        Integer port = environment.getProperty("server.port", Integer.class);
        log.info("应用端口: {}", port);

        String swaggerUrl = "http://localhost:" + port + "/doc.html";
        log.info("Swagger 地址: {}", swaggerUrl);
    }
}
