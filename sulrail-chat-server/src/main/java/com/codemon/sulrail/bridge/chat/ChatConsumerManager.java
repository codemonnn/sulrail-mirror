package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import com.codemon.sulrail.infra.server.ServerInstanceIdProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Service
@Slf4j
public class ChatConsumerManager {
    private final ServerInstanceIdProvider serverInstanceIdProvider;
    private final RedisTemplate<String, String> redisTemplate;
    private final StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessagePayload>> chatStreamMessageListenerContainer;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final Map<String, SubscriptionInfo> subscriptionInfos;
    private final String roomStreamPrefix;

    protected ChatConsumerManager(
            ServerInstanceIdProvider serverInstanceIdProvider,
            RedisTemplate<String, String> redisTemplate,
            StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessagePayload>> chatStreamMessageListenerContainer,
            @Value("${stream.prefix.chat}") String roomStreamPrefix,
            ApplicationEventPublisher applicationEventPublisher) {
        this.serverInstanceIdProvider = serverInstanceIdProvider;
        this.redisTemplate = redisTemplate;
        this.chatStreamMessageListenerContainer = chatStreamMessageListenerContainer;
        this.subscriptionInfos = new ConcurrentHashMap<>();
        this.roomStreamPrefix = roomStreamPrefix;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void subscribe(Long roomId) {
        String streamKey = createStreamKey(roomId);

        subscriptionInfos.computeIfAbsent(streamKey, key -> {
            String groupName = String.format("%s:%s", serverInstanceIdProvider.getId(), roomId);
            createConsumerGroupIfNotExists(streamKey, groupName);

            Consumer consumer = Consumer.from(groupName, streamKey);
            Subscription subscription = chatStreamMessageListenerContainer.receive(
                    consumer,
                    StreamOffset.create(streamKey, ReadOffset.lastConsumed()),
                    new ChatConsumer(consumer, redisTemplate, applicationEventPublisher)
            );

            return new SubscriptionInfo(consumer, subscription);
        });
    }

    public void unsubscribe(Long roomId) {
        String streamKey = createStreamKey(roomId);

        subscriptionInfos.computeIfPresent(streamKey, (key, subscriptionInfo) -> {
            try {
                subscriptionInfo.subscription.cancel();
                subscriptionInfo.subscription.await(Duration.ofSeconds(1));
            } catch (InterruptedException exception) {
                log.warn(exception.getCause().getMessage());
            }

            String groupName = subscriptionInfo.consumer.getGroup();
            redisTemplate.opsForStream().destroyGroup(streamKey, groupName);

            return null;
        });
    }

    private void createConsumerGroupIfNotExists(String streamKey, String groupName) {
        try {
            redisTemplate.opsForStream().createGroup(streamKey, ReadOffset.latest(), groupName);
        } catch (RedisSystemException exception) {
            log.warn(exception.getCause().getMessage());
        }
    }

    private String createStreamKey(Long chatRoomId) {
        return roomStreamPrefix + chatRoomId.toString();
    }

    private record SubscriptionInfo (
            Consumer consumer,
            Subscription subscription
    ){  }
}
