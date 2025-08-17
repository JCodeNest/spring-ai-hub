package cn.jcodenest.ai.hub.modulerag.core;

import cn.jcodenest.ai.hub.entity.IQSSearchResponse;
import cn.jcodenest.ai.hub.exception.BaseException;
import cn.jcodenest.ai.hub.modulerag.properties.IQSSearchProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * IQS 搜索引擎
 * <p>
 * <a href="https://help.aliyun.com/document_detail/2883041.html">通晓搜索</a>
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Component
@EnableConfigurationProperties(IQSSearchProperties.class)
public class IQSSearchEngine {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final IQSSearchProperties iqsSearchProperties;

    /**
     * 搜索时间范围，
     */
    private static final String TIME_RANGE = "OneWeek";

    /**
     * 基础 URL
     */
    private static final String BASE_URL = "https://cloud-iqs.aliyuncs.com/";

    /**
     * 构造函数
     *
     * @param restClientBuilder    RestClient 构建器
     * @param iqsSearchProperties  IQS 搜索属性
     * @param responseErrorHandler 响应错误处理程序
     */
    public IQSSearchEngine(RestClient.Builder restClientBuilder,
                           IQSSearchProperties iqsSearchProperties,
                           ResponseErrorHandler responseErrorHandler) {

        this.objectMapper = new ObjectMapper();
        this.iqsSearchProperties = iqsSearchProperties;
        this.restClient = restClientBuilder
                .baseUrl(BASE_URL)
                .defaultHeaders(getHeaders())
                .defaultStatusHandler(responseErrorHandler)
                .build();
    }

    /**
     * 搜索
     *
     * @param query 查询字符串
     * @return 搜索响应
     * @throws JsonProcessingException JSON 处理异常
     */
    public IQSSearchResponse search(String query) throws JsonProcessingException {
        // 构造请求数据
        Map<String, Boolean> reqDataContents = new HashMap<>();
        // 开启主要文本内容
        reqDataContents.put("mainText", true);
        // IQS 目前的 Markdown 文档效果不好，所以关闭
        reqDataContents.put("markdownText", false);
        // 开启重新排序分数
        reqDataContents.put("rerankScore", true);

        // 构造请求体
        Map<String, Object> reqData = new HashMap<>();
        // 查询信息
        reqData.put("query", query);
        // 时间范围
        reqData.put("timeRange", TIME_RANGE);
        // 引擎类型
        reqData.put("engineType", "Generic");
        // 请求数据内容
        reqData.put("contents", reqDataContents);
        // 将请求数据转换为 JSON 字符串
        String jsonReqData = objectMapper.writeValueAsString(reqData);

        // 编码查询字符串，解决特殊字符问题
        // String encodeQ = URLEncoder.encode(query, StandardCharsets.UTF_8);
        // 发送 POST 请求
        ResponseEntity<IQSSearchResponse> response = this.restClient.post()
                .uri(
                        "/search/unified?query={query}&timeRange={timeRange}",
                        query,
                        TIME_RANGE
                ).contentType(MediaType.APPLICATION_JSON)
                .body(jsonReqData)
                .retrieve()
                .toEntity(IQSSearchResponse.class);

        return genericSearchResult(response);
    }

    /**
     * 通用搜索结果处理
     *
     * @param response 响应实体
     * @return 搜索响应
     */
    private IQSSearchResponse genericSearchResult(ResponseEntity<IQSSearchResponse> response) {
        if ((Objects.equals(response.getStatusCode(), HttpStatus.OK)) && Objects.nonNull(response.getBody())) {
            return response.getBody();
        }

        throw new BaseException("搜索失败, 状态码: " + response.getStatusCode().value());
    }

    /**
     * 获取请求头
     *
     * @return 请求头消费者
     */
    private Consumer<HttpHeaders> getHeaders() {
        return httpHeaders -> {
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            httpHeaders.set("user-agent", userAgent());

            if (StringUtils.hasText(this.iqsSearchProperties.getApiKey())) {
                httpHeaders.set("X-API-Key", this.iqsSearchProperties.getApiKey());
            }
        };
    }

    /**
     * 获取用户代理
     *
     * @return 用户代理字符串
     */
    private static String userAgent() {
        return String.format(
                "%s/%s; java/%s; platform/%s; processor/%s",
                "SpringAiAlibabaPlayground",
                "1.0.0",
                System.getProperty("java.version"),
                System.getProperty("os.name"),
                System.getProperty("os.arch")
        );
    }
}
