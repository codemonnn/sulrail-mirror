package com.codemon.sulrail.common.swagger.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class swaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server()
                        .url("https://i13d105.p.ssafy.io")
                        .description("개발 서버"))
                .addServersItem(new Server()
                        .url("http://localhost:8080")
                        .description("로컬 서버"));
    }
}
