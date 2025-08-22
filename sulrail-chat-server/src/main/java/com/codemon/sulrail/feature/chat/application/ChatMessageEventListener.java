package com.codemon.sulrail.feature.chat.application;

import com.codemon.sulrail.external.messaging.application.event.ChatMessageEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamListener;


@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatMessageEventListener implements StreamListener<String, ObjectRecord<String, ChatMessageEvent>> {
    private final String streamKey;
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void onMessage(ObjectRecord<String, ChatMessageEvent> message) {
        ChatMessageEvent chatMessageEvent = message.getValue();


        redisTemplate.opsForStream().acknowledge(streamKey, message);
    }
}
