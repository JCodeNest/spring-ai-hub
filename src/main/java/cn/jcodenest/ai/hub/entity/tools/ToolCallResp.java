package cn.jcodenest.ai.hub.entity.tools;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 工具调用响应（Tool Call Response）的数据传输对象（DTO）
 * <p>
 * 该类用于封装一次完整的工具调用流程中的所有信息，
 * 包括工具的状态、名称、参数、结果、耗时等，便于API返回和问题追踪。
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/17
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Data
public class ToolCallResp {

    /**
     * Tool的执行状态，表示工具是成功、失败还是正在运行
     */
    private ToolState status;

    /**
     * 被调用的工具的名称，例如 "BaiduMapSearchService"
     */
    private String toolName;

    /**
     * LLM生成的调用工具时使用的参数，为JSON格式的字符串
     */
    private String toolParameters;

    /**
     * 工具执行后，由LLM整合信息生成的最终自然语言结果
     */
    private String toolResult;

    /**
     * 工具执行开始的时间戳
     */
    private LocalDateTime toolStartTime;

    /**
     * 工具执行完成的时间戳
     */
    private LocalDateTime toolEndTime;

    /**
     * 如果工具执行失败，这里记录具体的错误信息
     */
    private String errorMessage;

    /**
     * LLM在决定调用工具时，可能附带的初步回复文本
     */
    private String toolInput;

    /**
     * 工具执行的耗时，单位为毫秒（ms）
     */
    private Long toolCostTime;

    /**
     * 工具函数直接返回的中间结果（通常是JSON字符串），在发送给LLM之前的结果
     * (当前代码逻辑中未使用该字段，可备用)
     */
    private String toolResponse;

    /**
     * 工具执行状态的枚举
     */
    @Getter
    @AllArgsConstructor(access = AccessLevel.PROTECTED)
    public enum ToolState {

        /**
         * 工具执行成功
         */
        SUCCESS,

        /**
         * 工具执行失败
         */
        FAILURE,

        /**
         * 工具状态未知
         */
        UNKNOWN,

        /**
         * 工具执行中
         */
        RUNNING,
    }

    /**
     * 静态工厂方法，创建一个空的响应实例
     *
     * @return 新的ToolCallResp实例
     */
    public static ToolCallResp toolCallResp() {
        ToolCallResp resp = new ToolCallResp();
        // 默认状态为未知
        resp.setStatus(ToolState.UNKNOWN);
        return resp;
    }

    /**
     * 静态工厂方法，创建一个标记为 “开始执行” 的响应实例
     *
     * @param toolInput      LLM的初步回复
     * @param toolName       工具名称
     * @param toolParameters 工具参数
     * @return 配置好的ToolCallResp实例
     */
    public static ToolCallResp startExecute(String toolInput, String toolName, String toolParameters) {
        var res = new ToolCallResp();
        res.setToolName(toolName);
        res.setToolParameters(toolParameters);
        res.setToolInput(toolInput);
        res.setToolStartTime(LocalDateTime.now());
        res.setStatus(ToolState.RUNNING);
        return res;
    }

    /**
     * 静态工厂方法，创建一个标记为“执行结束”的响应实例
     * (此方法在当前逻辑中未被直接使用，但可作为工具方法保留)
     *
     * @param status        最终状态
     * @param toolStartTime 开始时间
     * @param toolResult    最终结果
     * @return 配置好的ToolCallResp实例
     */
    public static ToolCallResp endExecute(ToolState status, LocalDateTime toolStartTime, String toolResult) {
        var res = new ToolCallResp();
        res.setToolResult(toolResult);
        res.setToolEndTime(LocalDateTime.now());
        res.setStatus(status);
        res.setToolCostTime(Duration.between(toolStartTime, res.getToolEndTime()).toMillis());
        return res;
    }
}
