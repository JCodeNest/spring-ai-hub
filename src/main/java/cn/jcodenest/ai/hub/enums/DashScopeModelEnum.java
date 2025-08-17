package cn.jcodenest.ai.hub.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * DashScope 模型枚举
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public enum DashScopeModelEnum {

    DEEPSEEK_R1("deepseek-r1", "包含 671B 参数，激活 37B，在后训练阶段大规模使用了强化学习技术，在仅有极少标注数据的情况下，极大提升了模型推理能力，尤其在数学、代码、自然语言推理等任务上"),
    DEEPSEEK_V3("deepseek-v3", "MoE 模型，671B 参数，激活 37B，在 14.8T Token 上进行了预训练，在长文本、代码、数学、百科、中文能力上表现优秀"),
    QWEN_PLUS("qwen-plus", "效果、速度、成本均衡"),
    QWEN_TURBO("qwen-turbo", "适合简单任务，速度快、成本极低"),
    QWEN_MAX("qwen-max", "适合复杂任务，推理能力最强"),
    QWEN_LONG("qwen-long", "适合大规模文本分析，效果与速度均衡、成本较低");

    /**
     * 模型名称
     */
    private final String name;

    /**
     * 模型描述
     */
    private final String description;

    /**
     * 根据 name 查找枚举
     *
     * @param name 模型名称
     * @return 对应枚举，若未找到返回 null
     */
    public static DashScopeModelEnum fromName(String name) {
        for (DashScopeModelEnum model : values()) {
            if (model.name.equalsIgnoreCase(name)) {
                return model;
            }
        }
        return null;
    }

    /**
     * 判断是否为 deepseek-r1
     *
     * @param name 模型名称
     * @return true 表示是 deepseek-r1，否则 false
     */
    public static boolean isDeepseekR1(String name) {
        return DEEPSEEK_R1.name.equalsIgnoreCase(name);
    }
}
