package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamListener;


@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatConsumer implements StreamListener<String, ObjectRecord<String, ChatMessagePayload>> {
    private final Consumer consumer;
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void onMessage(ObjectRecord<String, ChatMessagePayload> message) {
        ChatMessagePayload chatMessagePayload = message.getValue();
        log.info("Received chat message {}", message);

        redisTemplate.opsForStream().acknowledge(consumer.getGroup(), message);
    }
}
