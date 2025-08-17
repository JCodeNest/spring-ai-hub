package cn.jcodenest.ai.hub.mapper;

import cn.jcodenest.ai.hub.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 用户表 Mapper
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据 request_ip 查询用户
     *
     * @param requestIp 请求 IP
     * @return 用户对象
     */
    @Select("SELECT * FROM users WHERE request_ip = #{requestIp} LIMIT 1")
    User findByRequestIp(String requestIp);
}
