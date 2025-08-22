package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.result.ProduceResult;
import com.codemon.sulrail.chat.domain.MessageType;
import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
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
public class ChatProducer {
    private final String roomStreamPrefix;
    private final RedisTemplate<String, String> redisTemplate;

    public ChatProducer(@Value("${stream.prefix.chat}") String roomStreamPrefix, RedisTemplate<String, String> redisTemplate) {
        this.roomStreamPrefix = roomStreamPrefix;
        this.redisTemplate = redisTemplate;
    }

    public ProduceResult produceChatMessage(Long roomId, Long senderId, String content) {
        ChatMessagePayload chatMessagePayload = ChatMessagePayload.builder()
                .senderId(senderId)
                .chatRoomId(roomId)
                .content(content)
                .type(MessageType.CHAT)
                .build();

        ObjectRecord<String, ChatMessagePayload> record = StreamRecords.newRecord()
                .ofObject(chatMessagePayload)
                .withStreamKey(roomStreamPrefix + roomId.toString());

        RecordId id = redisTemplate.opsForStream()
                .add(record);

        return new ProduceResult(LocalDateTime.ofInstant(Instant.ofEpochMilli(id.getTimestamp()), ZoneId.systemDefault()), id.getSequence());
    }
}
