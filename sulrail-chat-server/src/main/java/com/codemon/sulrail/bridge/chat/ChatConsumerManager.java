package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatConsumerManager {
    private final RedisConnectionFactory redisConnectionFactory;
    private final StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessagePayload>> chatStreamMessageListenerContainer;
    private final Map<String, Subscription> subscriptions = new ConcurrentHashMap<>();
    private final RedisTemplate<String, String> redisTemplate;

    @Value("${stream.prefix.chat}")
    private String roomPrefix;

    public void subscribe(Long roomId) {
        String streamKey = createStreamKey(roomId);

        if (subscriptions.containsKey(streamKey)) {
            return;
        }

        Subscription subscription;
        try {
            createConsumerGroupIfNotExists(streamKey);
            subscription = chatStreamMessageListenerContainer.receive(
                    Consumer.from(streamKey, InetAddress.getLocalHost().getHostName()),
                    StreamOffset.create(streamKey, ReadOffset.lastConsumed()),
                    new ChatConsumer(streamKey, redisTemplate)
            );
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }

        // TODO: redis stream container 에서 구독 정보를 따로 관리할 수 있는 것이 확인된다면 subscriptions를 없애주세요.
        Subscription raceCheck = subscriptions.putIfAbsent(streamKey, subscription);
        if (raceCheck != null) {
            subscription.cancel();
        }
    }

    public void unsubscribe(Long roomId) {
        String streamKey = createStreamKey(roomId);

        subscriptions.computeIfPresent(streamKey, (key, subscription) -> {
            subscription.cancel();
            return null;
        });
    }

    private void createConsumerGroupIfNotExists(String streamKey){
        try {
            try {
                redisConnectionFactory.getConnection().streamCommands()
                        .xGroupCreate(streamKey.getBytes(), streamKey, ReadOffset.from("0-0"), true);
            } catch (RedisSystemException exception) {
                log.warn(exception.getCause().getMessage());
            }
        }
        catch (RedisSystemException ex){
            log.error(ex.getMessage());
        }
    }

    private String createStreamKey(Long chatRoomId) {
        return roomPrefix + chatRoomId;
    }
}
