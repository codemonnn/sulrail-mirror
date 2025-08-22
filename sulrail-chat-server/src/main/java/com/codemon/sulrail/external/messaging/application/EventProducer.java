package com.codemon.sulrail.external.messaging.application;

import com.codemon.sulrail.external.messaging.application.result.ProduceEventResult;
import com.codemon.sulrail.feature.chat.domain.MessageType;
import com.codemon.sulrail.external.messaging.application.event.ChatMessageEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class EventProducer {
    private final String roomStreamPrefix;
    private final RedisTemplate<String, String> redisTemplate;

    public EventProducer(@Value("${chat.room.prefix}") String roomStreamPrefix, RedisTemplate<String, String> redisTemplate) {
        this.roomStreamPrefix = roomStreamPrefix;
        this.redisTemplate = redisTemplate;
    }

    public ProduceEventResult produceChatMessageEvent(Long roomId, Long senderId, String content) {
        ChatMessageEvent chatMessageEvent = ChatMessageEvent.builder()
                .senderId(senderId)
                .chatRoomId(roomId)
                .content(content)
                .type(MessageType.CHAT)
                .build();

        ObjectRecord<String, ChatMessageEvent> record = StreamRecords.newRecord()
                .ofObject(chatMessageEvent)
                .withStreamKey(roomStreamPrefix + roomId.toString());

        RecordId id = redisTemplate.opsForStream()
                .add(record);

        return new ProduceEventResult(LocalDateTime.ofInstant(Instant.ofEpochMilli(id.getTimestamp()), ZoneId.systemDefault()), id.getSequence());
    }
}
