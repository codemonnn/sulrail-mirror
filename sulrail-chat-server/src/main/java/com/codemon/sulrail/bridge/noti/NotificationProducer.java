package com.codemon.sulrail.bridge.noti;

import com.codemon.sulrail.bridge.noti.payload.NotificationPayload;
import com.codemon.sulrail.chat.event.NotifyChatEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.RedisStreamCommands;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class NotificationProducer {
    private final String notificationStreamPrefix;
    private final RedisTemplate<String, String> redisTemplate;

    @Autowired
    public NotificationProducer(@Value("${stream.prefix.notification}") String notificationStreamPrefix, RedisTemplate<String, String> redisTemplate) {
        this.notificationStreamPrefix = notificationStreamPrefix;
        this.redisTemplate = redisTemplate;
    }

    @Async
    @EventListener
    public void produceChatNotification(NotifyChatEvent event) {
        String streamKey = notificationStreamPrefix + "chat";

        NotificationPayload notificationPayload = NotificationPayload.builder()
                .senderId(event.senderId())
                .chatRoomId(event.roomId())
                .content(event.content())
                .type(event.type())
                .build();

        ObjectRecord<String, NotificationPayload> record = StreamRecords.newRecord()
                .ofObject(notificationPayload)
                .withStreamKey(streamKey);

        RedisStreamCommands.XAddOptions options = RedisStreamCommands.XAddOptions.maxlen(1000).approximateTrimming(true);
        redisTemplate.opsForStream().add(record, options);
    }
}
