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

        RecordId id = redisTemplate.opsForStream()
                .add(record);

        /*
        HACK: 모든 컨슈머가 메시지를 소비하였는지 확인하는 로직을 사용하기에는 구조가 적합하지 않다고 생각하여, 단순히 trim만 사용합니다.
              메시지는 영속화되고 있으므로 문제의 소지는 작다고 판단됩니다. 추후에 더 좋은 방법이 생각나면 개선하겠습니다.
              이대로 사용한다고 하여도, count 를 환경변수로 두는게 좋을 것 같습니다.
         */
        redisTemplate.opsForStream().trim(streamKey, 1000);

        return new ProduceResult(LocalDateTime.ofInstant(Instant.ofEpochMilli(id.getTimestamp()), ZoneId.systemDefault()), id.getSequence());
    }
}
