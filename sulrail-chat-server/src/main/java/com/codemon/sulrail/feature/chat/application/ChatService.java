package com.codemon.sulrail.feature.chat.application;

import com.codemon.sulrail.external.messaging.application.EventProducer;
import com.codemon.sulrail.external.messaging.application.result.ProduceEventResult;
import com.codemon.sulrail.feature.chat.domain.ChatMessage;
import com.codemon.sulrail.feature.chat.domain.ChatRoom;
import com.codemon.sulrail.feature.chat.domain.MessageType;
import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.chat.domain.Subscription;
import com.codemon.sulrail.feature.chat.persistence.ChatMessageRepository;
import com.codemon.sulrail.feature.chat.persistence.ChatRoomRepository;
import com.codemon.sulrail.feature.chat.persistence.ParticipantRepository;
import com.codemon.sulrail.feature.chat.persistence.SubscriptionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatService {
    private final EventProducer eventProducer;
    private final ParticipantRepository participantRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;

    @Transactional
    public boolean subscribe(String subscriptionId, Long memberId, Long chatRoomId) {
        Boolean existing = participantRepository.existsByChatRoomIdAndMemberIdAndIsLeftFalse(chatRoomId, memberId);
        if (!existing) {
            log.info("존재하지 않는 참가자의 구독 요청: subs={} member={} chatRoom={}", subscriptionId, memberId, chatRoomId);
            return false;
        }

        Subscription subscription = new Subscription(subscriptionId, memberId, chatRoomId);
        subscriptionRepository.save(subscription);

        return true;
    }

    public boolean sendChatMessage(Long roomId, Long senderId, String content) {
        ProduceEventResult result = eventProducer.produceChatMessageEvent(roomId, senderId, content);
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

        return true;
    }

    @Transactional
    public boolean visit(String subscriptionId) {
        Optional<Subscription> optionalSubscription = subscriptionRepository.findById(subscriptionId);
        if (optionalSubscription.isEmpty()) {
            return false;
        }
        Subscription subscription = optionalSubscription.get();

        Optional<Participant> optionalParticipant = participantRepository.findByMemberIdAndChatRoomId(subscription.getMemberId(), subscription.getChatRoomId());
        if (optionalParticipant.isEmpty()) {
            return false;
        }
        Participant participant = optionalParticipant.get();

        participant.visit();
        subscriptionRepository.delete(subscription);

        return true;
    }
}
