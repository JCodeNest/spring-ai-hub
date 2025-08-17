package cn.jcodenest.ai.hub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户实体
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("users")
public class User {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("request_time")
    private String requestTime;

    @TableField("request_ip")
    private String requestIp;

    @TableField("request_count")
    private int requestCount;

    @Builder.Default // 默认值
    @TableField("max_request_count")
    private int maxRequestCount = Integer.MAX_VALUE;

    @TableField("request_uri")
    private String requestUri;
}
