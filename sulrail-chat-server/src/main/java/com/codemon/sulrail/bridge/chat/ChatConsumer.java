package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamListener;


@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatConsumer implements StreamListener<String, ObjectRecord<String, ChatMessagePayload>> {
    private final String streamKey;
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void onMessage(ObjectRecord<String, ChatMessagePayload> message) {
        ChatMessagePayload chatMessagePayload = message.getValue();


        redisTemplate.opsForStream().acknowledge(streamKey, message);
    }
}
