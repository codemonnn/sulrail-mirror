package com.codemon.sulrail.feature.chat.config;

import com.codemon.sulrail.external.messaging.application.event.ChatMessageEvent;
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
    public StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessageEvent>> chatStreamMessageListenerContainer() {
        StreamMessageListenerContainerOptions<String, ObjectRecord<String, ChatMessageEvent>> options =
                StreamMessageListenerContainerOptions.builder()
                        .pollTimeout(Duration.ofSeconds(1))
                        .targetType(ChatMessageEvent.class)
                        .build();

        StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessageEvent>> container =
                StreamMessageListenerContainer.create(redisConnectionFactory, options);

        container.start();
        return container;
    }
}
