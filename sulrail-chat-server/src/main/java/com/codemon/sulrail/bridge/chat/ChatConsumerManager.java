package com.codemon.sulrail.bridge.chat;

import com.codemon.sulrail.bridge.chat.payload.ChatMessagePayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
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

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


@Service
@Slf4j
public class ChatConsumerManager {
    private final RedisConnectionFactory redisConnectionFactory;
    private final RedisTemplate<String, String> redisTemplate;
    private final StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessagePayload>> chatStreamMessageListenerContainer;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final Map<String, SubscriptionInfo> subscriptionInfos;
    private final String roomStreamPrefix;

    protected ChatConsumerManager(
            RedisConnectionFactory redisConnectionFactory,
            RedisTemplate<String, String> redisTemplate,
            StreamMessageListenerContainer<String, ObjectRecord<String, ChatMessagePayload>> chatStreamMessageListenerContainer,
            @Value("${stream.prefix.chat}") String roomStreamPrefix,
            ApplicationEventPublisher applicationEventPublisher) {
        this.redisConnectionFactory = redisConnectionFactory;
        this.redisTemplate = redisTemplate;
        this.chatStreamMessageListenerContainer = chatStreamMessageListenerContainer;
        this.subscriptionInfos = new ConcurrentHashMap<>();
        this.roomStreamPrefix = roomStreamPrefix;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void subscribe(Long roomId) {
        String streamKey = createStreamKey(roomId);

        // TODO: 그룹은 UUID로 생성되고 있으므로, 서버 종료 후에는 추적하기 어렵습니다. 따라서 서버 종료 시 모든 그룹 삭제 로직이 필요합니다.
        //  Idle 그룹은 redis 명령어로 가져올 수 있으며, 이에 대한 삭제 로직도 어딘가 구현되어야 합니다.
        subscriptionInfos.computeIfAbsent(streamKey, key -> {
            String groupName = UUID.randomUUID().toString();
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
            subscriptionInfo.subscription.cancel();

            String groupName = subscriptionInfo.consumer.getGroup();
            redisTemplate.opsForStream().destroyGroup(streamKey, groupName);

            return null;
        });
    }

    private void createConsumerGroupIfNotExists(String streamKey, String groupName) {
        try {
            try {
                redisConnectionFactory.getConnection().streamCommands()
                        .xGroupCreate(streamKey.getBytes(), groupName, ReadOffset.latest(), true);
            } catch (RedisSystemException exception) {
                log.warn(exception.getCause().getMessage());
            }
        }
        catch (RedisSystemException ex){
            log.error(ex.getMessage());
        }
    }

    private String createStreamKey(Long chatRoomId) {
        return roomStreamPrefix + chatRoomId;
    }

    private record SubscriptionInfo (
            Consumer consumer,
            Subscription subscription
    ){  }
}
