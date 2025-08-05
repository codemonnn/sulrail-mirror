package com.codemon.sulrail.infra.web.config;

import com.codemon.sulrail.infra.web.interceptor.LoggingInterceptor;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class WebConfig implements WebMvcConfigurer {
    private final LoggingInterceptor loggingInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loggingInterceptor)
                .addPathPatterns("/auth/**")
                .addPathPatterns("/user/**")
                .addPathPatterns("/mate/**")
                .addPathPatterns("/chat/**");
    }
}
