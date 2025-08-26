package com.codemon.sulrail.chat.application;

import com.codemon.sulrail.bridge.chat.ChatConsumerManager;
import com.codemon.sulrail.chat.event.NotifyChatEvent;
import com.codemon.sulrail.chat.persistence.ParticipantRepository;
import com.codemon.sulrail.chat.persistence.StompSubscriptionRepository;
import com.codemon.sulrail.bridge.chat.ChatProducer;
import com.codemon.sulrail.bridge.chat.result.ProduceResult;
import com.codemon.sulrail.chat.domain.ChatMessage;
import com.codemon.sulrail.chat.domain.ChatRoom;
import com.codemon.sulrail.chat.domain.MessageType;
import com.codemon.sulrail.chat.domain.Participant;
import com.codemon.sulrail.chat.domain.StompSubscription;
import com.codemon.sulrail.chat.persistence.ChatMessageRepository;
import com.codemon.sulrail.chat.persistence.ChatRoomRepository;
import com.codemon.sulrail.infra.server.ServerInstanceIdProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatService {
    private final ChatProducer chatProducer;
    private final ParticipantRepository participantRepository;
    private final StompSubscriptionRepository stompSubscriptionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final ChatConsumerManager chatConsumerManager;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ServerInstanceIdProvider serverInstanceIdProvider;

    private final Map<Long, Set<String>> chatRoomSubscribers = new ConcurrentHashMap<>();
    private final Map<Long, Object> roomLocks = new ConcurrentHashMap<>();

    @Transactional
    public boolean subscribe(String sessionId, Long memberId, Long chatRoomId) {
        Boolean existing = participantRepository.existsByChatRoomIdAndMemberIdAndIsLeftFalse(chatRoomId, memberId);
        if (!existing) {
            log.info("존재하지 않는 참가자의 구독 요청: sessionId={} member={} chatRoom={}", sessionId, memberId, chatRoomId);
            return false;
        }

        StompSubscription stompSubscription = new StompSubscription(sessionId, serverInstanceIdProvider.getId(), memberId, chatRoomId);
        stompSubscriptionRepository.save(stompSubscription);

        chatRoomSubscribers
                .computeIfAbsent(chatRoomId, k -> ConcurrentHashMap.newKeySet())
                .add(sessionId);
        updateStreamSubscription(chatRoomId);

        return true;
    }

    public boolean sendChatMessage(Long roomId, Long senderId, String content) {
        ProduceResult result = chatProducer.produceChatMessage(roomId, senderId, content);
        log.info("ChatMessageEvent produced: {}", result);

        ChatMessage chatMessage = ChatMessage.builder()
                .type(MessageType.CHAT)
                .chatRoomId(roomId)
                .senderId(senderId)
                .content(content)
                .sentAt(result.sentAt())
                .sequence(result.sequence())
                .build();
        chatMessageRepository.save(chatMessage);

        ChatRoom chatRoom = chatRoomRepository.findById(roomId).orElse(new ChatRoom(roomId));
        chatRoom.receiveLastMessage(chatMessage.getContent(), chatMessage.getSentAt());
        chatRoomRepository.save(chatRoom);

        publishNotifyEvent(roomId, senderId, content);

        return true;
    }

    @Transactional
    public boolean unsubscribe(String sessionId) {
        Optional<StompSubscription> optionalSubscription = stompSubscriptionRepository.findById(sessionId);
        if (optionalSubscription.isEmpty()) {
            return false;
        }
        StompSubscription stompSubscription = optionalSubscription.get();

        Optional<Participant> optionalParticipant = participantRepository.findByMemberIdAndChatRoomId(stompSubscription.getMemberId(), stompSubscription.getChatRoomId());
        if (optionalParticipant.isEmpty()) {
            return false;
        }
        Participant participant = optionalParticipant.get();

        participant.visit();
        stompSubscriptionRepository.delete(stompSubscription);

        chatRoomSubscribers.computeIfPresent(stompSubscription.getChatRoomId(), (key, subscribers) -> {
            subscribers.remove(sessionId);
            return subscribers.isEmpty() ? null : subscribers;
        });
        updateStreamSubscription(stompSubscription.getChatRoomId());

        return true;
    }

    private Object getLock(Long roomId) {
        return roomLocks.computeIfAbsent(roomId, k -> new Object());
    }

    private void updateStreamSubscription(Long roomId) {
        synchronized (getLock(roomId)) {
            boolean stompSubscribeExists = chatRoomSubscribers.containsKey(roomId);
            if (stompSubscribeExists) {
                chatConsumerManager.subscribe(roomId);
            } else {
                chatConsumerManager.unsubscribe(roomId);
            }
        }
    }

    private void publishNotifyEvent(Long roomId, Long senderId, String content) {
        NotifyChatEvent event = NotifyChatEvent.builder()
                .roomId(roomId)
                .senderId(senderId)
                .content(content)
                .type(MessageType.CHAT)
                .build();

        applicationEventPublisher.publishEvent(event);
    }
}
