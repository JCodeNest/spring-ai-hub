package cn.jcodenest.ai.hub.tools;

import cn.jcodenest.ai.hub.service.ToolsService;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.metadata.ToolMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * 工具初始化与注册中心
 * <p>
 * 这个组件负责创建和配置所有可用的工具（ToolCallback），
 * 并将它们提供给 {@link ToolsService} 它从配置文件中读取API密钥，
 * 并为每个工具定义了名称、描述和输入参数的 JSON Schema
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Component
public class ToolsInit {

    /**
     * 百度翻译的 AK
     */
    @Value("${jcode.tool-calling.baidu.translate.app-id}")
    private String appId;

    /**
     * 百度翻译的 SK
     */
    @Value("${jcode.tool-calling.baidu.translate.secret-key}")
    private String secretKey;

    /**
     * 百度地图的 AK
     */
    @Value("${jcode.tool-calling.baidu.map.map-api-key}")
    private String mapApiKey;

    private final RestClient.Builder restClientBuilder;
    private final ResponseErrorHandler responseErrorHandler;

    /**
     * 构造函数
     *
     * @param restClientBuilder    RestClient构造器
     * @param responseErrorHandler HTTP响应错误处理器
     */
    public ToolsInit(RestClient.Builder restClientBuilder, ResponseErrorHandler responseErrorHandler) {
        this.restClientBuilder = restClientBuilder;
        this.responseErrorHandler = responseErrorHandler;
    }

    /**
     * 获取所有已配置的工具列表
     *
     * @return 包含所有工具回调的列表
     */
    public List<ToolCallback> getTools() {
        return List.of(buildBaiduTranslateTools(), buildBaiduMapTools());
    }

    /**
     * 构建百度翻译工具
     *
     * @return 百度翻译工具的ToolCallback实例
     */
    private ToolCallback buildBaiduTranslateTools() {
        return FunctionToolCallback
                .builder(
                        // 为工具指定一个唯一名称，LLM将通过此名称调用
                        "BaiduTranslateService",
                        // 工具的实现实例
                        new BaiduTranslateTools(appId, secretKey, restClientBuilder, responseErrorHandler)
                )
                // 工具的功能描述，LLM会根据此描述判断何时使用该工具
                .description("用于通用文本翻译的百度翻译功能。")
                // [优化]：JSON Schema 只定义输入（Request），这是LLM生成调用参数的依据
                .inputSchema(
                        """
                                {
                                    "type": "object",
                                    "properties": {
                                        "Request": {
                                            "type": "object",
                                            "description": "将文本翻译成目标语言的请求。",
                                            "properties": {
                                                "q": {
                                                    "type": "string",
                                                    "description": "需要翻译的内容。"
                                                },
                                                "from": {
                                                    "type": "string",
                                                    "description": "源语言。"
                                                },
                                                "to": {
                                                    "type": "string",
                                                    "description": "目标语言。"
                                                }
                                            },
                                            "required": ["q", "from", "to"]
                                        }
                                    },
                                    "required": ["Request"]
                                }
                                """
                )
                .inputType(BaiduTranslateTools.BaiduTranslateToolRequest.class)
                .toolMetadata(ToolMetadata.builder().returnDirect(false).build())
                .build();
    }

    /**
     * 构建百度地图工具
     *
     * @return 百度地图工具的ToolCallback实例
     */
    private ToolCallback buildBaiduMapTools() {
        return FunctionToolCallback.builder(
                        // 为工具指定一个唯一名称，LLM将通过此名称调用
                        "BaiduMapSearchService",
                        // 工具的实现实例
                        new BaiduMapTools(mapApiKey)
                )
                // [优化]：合并和精简描述
                .description("使用百度地图API查询指定地址的天气和周边设施信息。")
                // [优化]：JSON Schema 只定义输入（Request）
                .inputSchema(
                        """
                                {
                                    "type": "object",
                                    "properties": {
                                        "Request": {
                                            "type": "object",
                                            "description": "获取指定地址的天气状况和特定类型的设施信息。",
                                            "properties": {
                                                "address": {
                                                    "type": "string",
                                                    "description": "地址。"
                                                },
                                                "facilityType": {
                                                    "type": "string",
                                                    "description": "设施类型 (例如: 银行, 机场, 餐厅)。"
                                                }
                                            },
                                            "required": ["address"]
                                        }
                                    },
                                    "required": ["Request"]
                                }
                                """
                ).inputType(BaiduMapTools.BaiduMapToolRequest.class)
                .toolMetadata(ToolMetadata.builder().returnDirect(false).build())
                .build();
    }
}
