package cn.jcodenest.ai.hub.tools;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.DigestUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;

/**
 * 百度翻译工具实现类
 * <p>
 * 该工具封装了对百度翻译通用文本翻译API的调用。
 * 实现了 {@link BiFunction} 接口，使其可以被 Spring AI 框架作为工具函数调用。
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class BaiduTranslateTools implements BiFunction<BaiduTranslateTools.BaiduTranslateToolRequest, ToolContext, BaiduTranslateTools.BaiduTranslateToolResponse> {

    /**
     * 百度翻译API的URL。
     */
    private static final String BAIDU_TRANSLATE_API_URL = "https://fanyi-api.baidu.com/api/trans/vip/translate";

    /**
     * ObjectMapper是线程安全的，可以作为静态常量复用
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * Random是线程安全的，可以作为静态常量复用
     */
    private static final Random RANDOM = new Random();

    /**
     * 百度翻译API的appId
     */
    private final String appId;

    /**
     * 百度翻译API的密钥
     */
    private final String secretKey;

    /**
     * RestClient 实例，用于发送HTTP请求
     */
    private final RestClient restClient;

    /**
     * 构造函数
     *
     * @param appId                百度翻译API的APP ID
     * @param secretKey            百度翻译API的密钥
     * @param restClientBuilder    用于构建RestClient的Builder
     * @param responseErrorHandler 用于处理HTTP请求错误的处理器
     */
    public BaiduTranslateTools(String appId, String secretKey, RestClient.Builder restClientBuilder, ResponseErrorHandler responseErrorHandler) {
        this.appId = appId;
        this.secretKey = secretKey;
        this.restClient = restClientBuilder.baseUrl(BAIDU_TRANSLATE_API_URL)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded")
                .defaultStatusHandler(responseErrorHandler).build();
    }

    /**
     * 工具执行的入口方法
     *
     * @param baiduTranslateToolRequest 包含待翻译文本、源语言和目标语言的请求对象
     * @param toolContext               工具执行的上下文（当前未使用）
     * @return 包含翻译结果的响应对象。
     */
    @Override
    public BaiduTranslateToolResponse apply(BaiduTranslateToolRequest baiduTranslateToolRequest, ToolContext toolContext) {
        Request request = baiduTranslateToolRequest.input;

        // 校验输入参数是否有效
        if (request == null || !StringUtils.hasText(request.q) || !StringUtils.hasText(request.from) || !StringUtils.hasText(request.to)) {
            log.warn("Invalid translate request, one of the required fields is empty.");
            return new BaiduTranslateToolResponse(new Response(Map.of("error", "Invalid request parameters.")));
        }

        // 生成百度翻译API所需的salt和sign
        String salt = String.valueOf(RANDOM.nextInt(100000));
        String sign = DigestUtils.md5DigestAsHex((this.appId + request.q + salt + this.secretKey).getBytes());

        try {
            // 构建请求体
            MultiValueMap<String, String> body = this.constructRequestBody(request, salt, sign);
            // 发送POST请求
            String respData = this.restClient.post()
                    .uri(BAIDU_TRANSLATE_API_URL)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            // 解析并返回响应
            return this.parseResponse(respData);
        } catch (Exception e) {
            log.error("Error occurred while calling Baidu Translate API.", e);
            // 在发生异常时返回一个包含错误信息的响应
            return new BaiduTranslateToolResponse(new Response(Map.of("error", e.getMessage())));
        }
    }

    /**
     * 构建发送到百度翻译API的请求体
     *
     * @param request 用户请求
     * @param salt    随机盐
     * @param sign    签名
     * @return 包含所有请求参数的MultiValueMap
     */
    private MultiValueMap<String, String> constructRequestBody(Request request, String salt, String sign) {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("q", request.q);
        body.add("from", request.from);
        body.add("to", request.to);
        body.add("appid", this.appId);
        body.add("salt", salt);
        body.add("sign", sign);
        return body;
    }

    /**
     * 解析百度翻译API返回的JSON字符串
     *
     * @param responseData API响应体
     * @return 封装好的工具响应对象
     */
    private BaiduTranslateToolResponse parseResponse(String responseData) {
        if (!StringUtils.hasText(responseData)) {
            return new BaiduTranslateToolResponse(new Response(Map.of("error", "Empty response from API.")));
        }

        try {
            // 尝试按成功响应的结构解析
            TranslationResponse responseList = OBJECT_MAPPER.readValue(responseData, TranslationResponse.class);
            Map<String, String> translations = new HashMap<>();
            String to = responseList.to;
            List<TranslationResult> translationsList = responseList.trans_result;

            if (translationsList != null) {
                for (TranslationResult translation : translationsList) {
                    translations.put(to, translation.dst);
                    log.debug("Translated text to {}: {}", to, translation.dst);
                }
            }
            return new BaiduTranslateToolResponse(new Response(translations));

        } catch (Exception var11) {
            // 如果成功结构解析失败，尝试按错误响应的结构解析
            try {
                Map<String, String> errorResponse = OBJECT_MAPPER.readValue(responseData, OBJECT_MAPPER.getTypeFactory()
                        .constructMapType(Map.class, String.class, String.class));
                log.error("Translation API returned an error. Please check Baidu API documentation for error_code: {}", errorResponse);
                return new BaiduTranslateToolResponse(new Response(errorResponse));
            } catch (Exception parseException) {
                log.error("Failed to parse translate API response: {}", responseData, parseException);
                return new BaiduTranslateToolResponse(new Response(Map.of("error", "Failed to parse API response.")));
            }
        }
    }

    /**
     * 工具请求的记录类，用于封装输入参数
     */
    public record BaiduTranslateToolRequest(@JsonProperty("Request") Request input) {
    }

    /**
     * 工具响应的记录类，用于封装输出结果
     */
    public record BaiduTranslateToolResponse(@JsonProperty("Response") Response output) {
    }

    /**
     * 工具请求的记录类，用于封装输入参数
     *
     * @param q    需要翻译的内容
     * @param from 源语言
     * @param to   目标语言
     */
    @JsonClassDescription("将文本翻译成目标语言的请求")
    public record Request(
            @JsonProperty(required = true, value = "q")
            @JsonPropertyDescription("需要翻译的内容")
            String q,

            @JsonProperty(required = true, value = "from")
            @JsonPropertyDescription("源语言")
            String from,

            @JsonProperty(required = true, value = "to")
            @JsonPropertyDescription("目标语言")
            String to
    ) {
    }

    /**
     * 翻译结果的响应
     *
     * @param translatedTexts 翻译结果，键为目标语言，值为翻译后的文本
     */
    @JsonClassDescription("翻译结果的响应")
    public record Response(Map<String, String> translatedTexts) {
    }

    /**
     * 对应百度翻译API完整响应的数据结构
     */
    public record TranslationResponse(
            @JsonProperty("from") String from,
            @JsonProperty("to") String to,
            @JsonProperty("trans_result") List<TranslationResult> trans_result
    ) {
    }

    /**
     * 对应百度翻译API中翻译结果部分的数据结构
     */
    public record TranslationResult(
            @JsonProperty("src") String src,
            @JsonProperty("dst") String dst
    ) {
    }
}
