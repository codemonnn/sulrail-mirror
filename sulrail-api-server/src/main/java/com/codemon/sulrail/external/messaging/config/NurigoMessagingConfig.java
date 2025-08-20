package com.codemon.sulrail.external.messaging.config;

import net.nurigo.sdk.NurigoApp;
import net.nurigo.sdk.message.service.DefaultMessageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NurigoMessagingConfig {
    @Value("${message.domain}")
    private String domain;
    @Value("${message.key}")
    private String key;
    @Value("${message.secret}")
    private String secret;

    @Bean
    public DefaultMessageService defaultMessageService() {
        return NurigoApp.INSTANCE.initialize(key, secret, domain);
    }
}
