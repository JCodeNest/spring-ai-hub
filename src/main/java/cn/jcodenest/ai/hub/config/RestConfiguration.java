package cn.jcodenest.ai.hub.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.concurrent.TimeUnit;

/**
 * Spring RestClient 配置类(基于 Apache HttpClient 5 的 RestClient)
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Configuration
public class RestConfiguration {

    /**
     * 配置一个 RestClient.Builder Bean
     * <p>
     * 解决 Apache HttpClient 5.x 中超时配置方法弃用的问题，
     * 采用了新的推荐方式来分离连接级别和请求级别的超时设置。
     *
     * @return 配置了自定义超时的 {@link RestClient.Builder} 实例
     */
    @Bean
    public RestClient.Builder createRestClient() {
        log.info("正在使用自定义超时配置初始化 RestClient...");

        // 步骤 1: 配置连接级别的参数 (ConnectionConfig)
        // ConnectionConfig 负责管理物理连接的属性，如建立连接的超时和数据传输的超时
        final ConnectionConfig connectionConfig = ConnectionConfig.custom()
                // 设置建立 TCP 连接的超时时间, 这是新版 HttpClient 推荐的配置方式
                .setConnectTimeout(Timeout.of(10, TimeUnit.MINUTES))
                // 设置从连接上读取数据的超时时间（Socket Timeout）, 这替代了旧版中的 setResponseTimeout
                .setSocketTimeout(Timeout.of(10, TimeUnit.MINUTES))
                .build();

        // 步骤 2: 创建连接管理器并应用 ConnectionConfig
        // PoolingHttpClientConnectionManager 用于管理连接池
        // 将上面创建的 ConnectionConfig 设置为连接池中所有连接的默认配置
        final PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setDefaultConnectionConfig(connectionConfig)
                .build();

        // 步骤 3: 配置请求级别的参数 (RequestConfig)
        // RequestConfig 负责管理单个 HTTP 请求的属性
        final RequestConfig requestConfig = RequestConfig.custom()
                // 设置从连接管理器（连接池）中获取一个可用连接的等待超时时间, 这个配置项并未弃用
                .setConnectionRequestTimeout(Timeout.of(10, TimeUnit.MINUTES))
                .build();

        // 步骤 4: 构建 HttpClient
        // 使用上面创建的连接管理器和默认请求配置来构建最终的 HttpClient 实例
        final HttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .build();

        // 步骤 5: 创建 Spring 的 RequestFactory 和 RestClient.Builder
        final HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
        return RestClient.builder().requestFactory(requestFactory);
    }
}
