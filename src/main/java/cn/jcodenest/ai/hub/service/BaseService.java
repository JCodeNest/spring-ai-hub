package cn.jcodenest.ai.hub.service;

import cn.jcodenest.ai.hub.exception.BaseException;
import cn.jcodenest.ai.hub.utils.ModelsUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * 基础服务类
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Service
public class BaseService {

    /**
     * 获取 DashScope 模型列表
     *
     * @return 模型列表
     */
    public Set<Map<String, String>> getDashScope() {
        Set<Map<String, String>> resultSet;
        try {
            resultSet = ModelsUtils.getDashScopeModels();
        } catch (IOException e) {
            log.error("获取 DashScope 模型失败", e);
            throw new BaseException("获取 DashScope 模型失败");
        }
        return resultSet;
    }
}
