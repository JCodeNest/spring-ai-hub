package cn.jcodenest.ai.hub.tools;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.function.BiFunction;

/**
 * 百度地图工具实现类
 * <p>
 * 该工具通过调用百度地图开放平台的多个API，实现了以下组合功能：
 * 1. 根据地址查询其行政区划代码（adcode）。
 * 2. 使用adcode查询该地区的天气信息。
 * 3. 根据地址和设施类型查询周边的兴趣点（POI）。
 * 最终将天气和周边设施信息整合后返回。
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
public class BaiduMapTools implements BiFunction<BaiduMapTools.BaiduMapToolRequest, ToolContext, BaiduMapTools.BaiduMapToolResponse> {

    /**
     * 百度地图API的基础URL
     */
    private static final String BAIDU_MAP_API_BASE_URL = "https://api.map.baidu.com";

    /**
     * ObjectMapper 是线程安全的，可以作为静态常量复用以提升性能
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 百度地图API的AK
     * <p>
     * 什么是AK？
     * 百度地图开放平台申请的AK，用于身份验证。
     */
    private final String ak;

    /**
     * RestClient 实例，用于发送HTTP请求
     */
    private final HttpClient httpClient;

    /**
     * 构造函数
     *
     * @param ak 百度地图开放平台的 Access Key
     */
    public BaiduMapTools(String ak) {
        this.ak = ak;
        // 初始化 HttpClient，配置版本和超时
        this.httpClient = HttpClient.newBuilder()
                // 配置 HTTP 2 版本，可以提升性能
                .version(HttpClient.Version.HTTP_2)
                // 配置连接超时时间，单位秒
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * 工具执行的入口方法
     *
     * @param baiduMapToolRequest 包含地址和设施类型的请求对象
     * @param toolContext         工具执行的上下文（当前未使用）
     * @return 包含天气和设施信息的响应对象
     */
    @Override
    public BaiduMapToolResponse apply(BaiduMapTools.BaiduMapToolRequest baiduMapToolRequest, ToolContext toolContext) {
        try {
            ObjectNode jsonObject = OBJECT_MAPPER.createObjectNode();

            // 1. 获取地址对应的城市编码
            String addressCityCodeResponse = getAddressCityCode(baiduMapToolRequest.input.address);
            JsonNode cityCodeJson = OBJECT_MAPPER.readTree(addressCityCodeResponse);
            JsonNode districtsArray = cityCodeJson.path("districts");

            if (districtsArray.isEmpty()) {
                return new BaiduMapToolResponse(new Response("No districts found for the address."));
            }

            // 2. 遍历获取到的区域，查询天气
            for (JsonNode district : districtsArray) {
                String adCode = district.path("adcode").asText();
                if (!adCode.isEmpty()) {
                    String weather = getWeather(adCode);
                    jsonObject.put("weather", weather);
                    // 通常找到第一个有效的 adcode 即可
                    break;
                }
            }

            // 3. 查询周边设施信息
            String facilityJsonStr = getFacilityInformation(baiduMapToolRequest.input.address, baiduMapToolRequest.input.facilityType);
            JsonNode facilityJson = OBJECT_MAPPER.readTree(facilityJsonStr);
            JsonNode resultsArray = facilityJson.path("results");

            if (resultsArray != null && !resultsArray.isEmpty()) {
                jsonObject.set("facilityInformation", resultsArray);
            } else {
                jsonObject.put("facilityInformation", "No facility information found.");
            }

            // 4. 组合结果并返回
            return new BaiduMapToolResponse(new Response(OBJECT_MAPPER.writeValueAsString(jsonObject)));
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断状态
            log.error("Error occurred while processing the Baidu Map request.", e);
            return new BaiduMapToolResponse(new Response("Error occurred while processing the request: " + e.getMessage()));
        } catch (Exception e) {
            // 捕获所有其他异常
            log.error("An unexpected error occurred in BaiduMapTools.", e);
            return new BaiduMapToolResponse(new Response("An unexpected error occurred: " + e.getMessage()));
        }
    }

    /**
     * 调用百度地图行政区划查询API获取城市编码
     *
     * @param address 详细地址
     * @return API返回的JSON字符串
     * @throws IOException          当网络请求失败时抛出
     * @throws InterruptedException 当线程在等待时被中断时抛出
     */
    public String getAddressCityCode(String address) throws IOException, InterruptedException {
        String path = String.format("/api_region_search/v1/?ak=%s&keyword=%s&sub_admin=0&extensions_code=1", ak, address);
        HttpRequest httpRequest = createGetRequest(path);
        HttpResponse<String> response = this.httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Failed to get address city code, status code: " + response.statusCode());
        }
        return response.body();
    }

    /**
     * 调用百度地图天气查询API
     *
     * @param cityCode 城市/区域的行政编码
     * @return API返回的天气信息JSON字符串
     * @throws IOException          当网络请求失败时抛出
     * @throws InterruptedException 当线程在等待时被中断时抛出
     */
    public String getWeather(String cityCode) throws IOException, InterruptedException {
        String path = String.format("/weather/v1/?ak=%s&district_id=%s&data_type=%s", ak, cityCode, "all");
        HttpRequest httpRequest = createGetRequest(path);
        HttpResponse<String> response = this.httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Failed to get weather information, status code: " + response.statusCode());
        }
        return response.body();
    }

    /**
     * 调用百度地图地点检索服务查询周边设施
     *
     * @param address      查询区域
     * @param facilityType 设施类型关键字（如：银行、饭店）
     * @return API返回的周边设施信息JSON字符串
     * @throws IOException          当网络请求失败时抛出
     * @throws InterruptedException 当线程在等待时被中断时抛出
     */
    public String getFacilityInformation(String address, String facilityType) throws IOException, InterruptedException {
        String path = String.format("/place/v2/search?query=%s&region=%s&output=json&ak=%s", facilityType, address, ak);
        HttpRequest httpRequest = createGetRequest(path);
        HttpResponse<String> response = this.httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Failed to get facility information, status code: " + response.statusCode());
        }
        return response.body();
    }

    /**
     * 创建一个GET类型的HTTP请求
     *
     * @param path API的路径和查询参数
     * @return HttpRequest对象
     */
    private HttpRequest createGetRequest(String path) {
        URI uri = URI.create(BAIDU_MAP_API_BASE_URL + path);
        return HttpRequest.newBuilder().uri(uri).GET().build();
    }

    /**
     * 百度地图工具的请求数据载体
     * record会自动生成构造器、equals、hashCode和toString方法
     */
    public record BaiduMapToolRequest(@JsonProperty("Request") Request input) {
    }

    /**
     * 百度地图工具的响应数据载体
     */
    public record BaiduMapToolResponse(@JsonProperty("Response") Response output) {
    }

    /**
     * 描述工具输入参数的内部记录
     *
     * @param address      查询的地址
     * @param facilityType 查询的设施类型 (例如: 银行, 机场, 餐厅)
     */
    @JsonClassDescription("获取指定地址的天气状况和特定类型的设施信息")
    public record Request(
            @JsonProperty(required = true, value = "address")
            @JsonPropertyDescription("地址")
            String address,

            // facilityType可能为空，所以标记为非必需
            @JsonProperty(required = false, value = "facilityType")
            @JsonPropertyDescription("设施类型 (例如: 银行, 机场, 餐厅)")
            String facilityType
    ) {
    }

    /**
     * 描述工具输出的内部记录
     *
     * @param message 包含查询结果的字符串（通常是JSON格式）
     */
    public record Response(String message) {
    }
}
