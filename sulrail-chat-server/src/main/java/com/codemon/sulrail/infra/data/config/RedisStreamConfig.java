package com.codemon.sulrail.infra.data.config;

import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamMessageListenerContainerOptions;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class RedisStreamConfig {
    private final RedisConnectionFactory redisConnectionFactory;

    @Bean
    public StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessagePayload>> chatStreamMessageListenerContainer() {
        StreamMessageListenerContainerOptions<String, ObjectRecord<String, ChatMessagePayload>> options =
                StreamMessageListenerContainerOptions.builder()
                        .pollTimeout(Duration.ofSeconds(1))
                        .targetType(ChatMessagePayload.class)
                        .build();

        StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessagePayload>> container =
                StreamMessageListenerContainer.create(redisConnectionFactory, options);

        container.start();
        return container;
    }
}
