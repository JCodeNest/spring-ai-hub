package cn.jcodenest.ai.hub.utils;

import cn.jcodenest.ai.hub.entity.dashscope.DashScopeModel;
import cn.jcodenest.ai.hub.entity.dashscope.DashScopeModels;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * AI 模型工具类
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-alibaba-playground
 * All rights reserved.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ModelsUtils {

    /**
     * 模型文件路径, 基于 classpath
     */
    private static final String MODELS_FILE_PATH = "models.yaml";

    /**
     * 模型名称
     */
    private static final String MODEL = "model";

    /**
     * 模型描述
     */
    private static final String DESC = "desc";

    /**
     * 获取 DashScope 模型列表
     *
     * @return 模型列表
     * @throws IOException 读取模型文件异常
     */
    public static Set<Map<String, String>> getDashScopeModels() throws IOException {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        InputStream resourceAsStream = ModelsUtils.class.getClassLoader().getResourceAsStream(MODELS_FILE_PATH);
        DashScopeModels dashScopeModels = mapper.readValue(resourceAsStream, DashScopeModels.class);

        Set<Map<String, String>> resultSet = new HashSet<>();
        for (DashScopeModel model : dashScopeModels.getDashScope()) {
            Map<String, String> modelMap = new HashMap<>();
            modelMap.put(MODEL, model.getName());
            modelMap.put(DESC, model.getDescription());
            resultSet.add(modelMap);
        }

        return resultSet;
    }
}
