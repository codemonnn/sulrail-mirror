package com.codemon.sulrail.feature.chat.application;

import com.codemon.sulrail.feature.chat.presentation.dto.ChatMessageEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatStreamProducer {
    private final RedisTemplate<String, String> redisTemplate;

    public ChatMessageEvent produce(String streamKey, ChatMessageEvent event) {
        ObjectRecord<String, ChatMessageEvent> record = StreamRecords.newRecord()
                .ofObject(event)
                .withStreamKey(streamKey);

        RecordId recordId = redisTemplate.opsForStream()
                .add(record);

        if (Objects.isNull(recordId)) {
            log.info("error sending event: {}", event);
        }


    }

}
