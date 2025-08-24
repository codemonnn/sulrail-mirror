package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.result.ProduceResult;
import com.codemon.sulrail.chat.domain.MessageType;
import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import com.codemon.sulrail.util.TimeParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisStreamCommands;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class ChatProducer {
    private final String roomStreamPrefix;
    private final RedisTemplate<String, String> redisTemplate;

    public ChatProducer(@Value("${stream.prefix.chat}") String roomStreamPrefix, RedisTemplate<String, String> redisTemplate) {
        this.roomStreamPrefix = roomStreamPrefix;
        this.redisTemplate = redisTemplate;
    }

    public ProduceResult produceChatMessage(Long roomId, Long senderId, String content) {
        String streamKey = roomStreamPrefix + roomId.toString();

        ChatMessagePayload chatMessagePayload = ChatMessagePayload.builder()
                .senderId(senderId)
                .chatRoomId(roomId)
                .content(content)
                .type(MessageType.CHAT)
                .build();

        ObjectRecord<String, ChatMessagePayload> record = StreamRecords.newRecord()
                .ofObject(chatMessagePayload)
                .withStreamKey(streamKey);

        RedisStreamCommands.XAddOptions options = RedisStreamCommands.XAddOptions.maxlen(1000).approximateTrimming(true);
        RecordId id = redisTemplate.opsForStream().add(record, options);

        return new ProduceResult(TimeParser.parseTimestamp(id.getTimestamp()), id.getSequence());
    }
}
