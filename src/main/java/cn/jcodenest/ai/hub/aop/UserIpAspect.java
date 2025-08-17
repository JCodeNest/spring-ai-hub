package cn.jcodenest.ai.hub.aop;

import cn.jcodenest.ai.hub.entity.User;
import cn.jcodenest.ai.hub.mapper.UserMapper;
import cn.jcodenest.ai.hub.utils.TimeUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 用户 IP 切面
 *
 * @author JCodeNest
 * @version 1.0.0
 * @since 2025/8/16
 * <p>
 * Copyright (c) 2025 spring-ai-hub
 * All rights reserved.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class UserIpAspect {

    private final HttpServletRequest request;
    private final UserMapper userMapper;

    @Pointcut("@annotation(cn.jcodenest.ai.hub.annotation.UserIp)")
    public void logUserIp() {
    }

    @After("logUserIp()")
    public void after() {
        String userIp = request.getRemoteAddr();
        String requestUri = request.getRequestURI();
        String requestTime = TimeUtils.getCurrentTime();

        log.info("User IP: {}, Time: {}, Uri: {}", userIp, requestTime, requestUri);

        User requestUser = userMapper.findByRequestIp(userIp);
        if (Objects.nonNull(requestUser)) {
            requestUser.setRequestTime(requestTime);
            requestUser.setRequestCount(requestUser.getRequestCount() + 1);
            requestUser.setRequestUri(requestUser.getRequestUri() + ", " + requestUri);
            userMapper.updateById(requestUser);
        } else {
            User newUser = User.builder()
                    .requestUri(requestUri)
                    .requestTime(requestTime)
                    .requestIp(userIp)
                    .requestCount(1)
                    .build();
            userMapper.insert(newUser);
        }
    }
}
