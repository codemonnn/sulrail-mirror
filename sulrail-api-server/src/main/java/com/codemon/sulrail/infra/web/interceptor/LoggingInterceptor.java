package com.codemon.sulrail.infra.web.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
@Slf4j
public class LoggingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info("요청 URI: " + request.getRequestURI());
        log.info("HTTP Method: " + request.getMethod());
        request.getParameterMap().forEach((key, values) -> {
            log.info("파라미터: {} = {}", key, Arrays.toString(values));
        });

        return true;
    }
}

