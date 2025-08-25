package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.event.ChatReceiveEvent;
import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import com.codemon.sulrail.chat.domain.MessageType;
import com.codemon.sulrail.util.TimeParser;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamListener;


@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatConsumer implements StreamListener<String, ObjectRecord<String, ChatMessagePayload>> {
    private final Consumer consumer;
    private final RedisTemplate<String, String> redisTemplate;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void onMessage(ObjectRecord<String, ChatMessagePayload> message) {
        ChatMessagePayload payload = message.getValue();

        ChatReceiveEvent chatReceiveEvent = ChatReceiveEvent.builder()
                .type(MessageType.CHAT)
                .roomId(payload.getChatRoomId())
                .senderId(payload.getSenderId())
                .content(payload.getContent())
                .sentAt(TimeParser.parseTimestamp(message.getId().getTimestamp()))
                .build();
        eventPublisher.publishEvent(chatReceiveEvent);

        redisTemplate.opsForStream().acknowledge(consumer.getGroup(), message);
    }
}
