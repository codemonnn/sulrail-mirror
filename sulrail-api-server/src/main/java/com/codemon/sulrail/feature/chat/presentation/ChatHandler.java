package com.codemon.sulrail.feature.chat.presentation;

import com.codemon.sulrail.feature.chat.application.ChatService;
import com.codemon.sulrail.feature.chat.application.command.CreateChatMessageCommand;
import com.codemon.sulrail.feature.chat.domain.MessageType;
import com.codemon.sulrail.feature.chat.presentation.dto.PublishedMessage;
import com.codemon.sulrail.feature.chat.presentation.dto.SubscribedMessage;
import com.codemon.sulrail.feature.notification.application.NotificationSender;
import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import com.codemon.sulrail.security.config.CustomAuthenticationToken;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpSession;
import org.springframework.messaging.simp.user.SimpSubscription;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Controller
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatHandler {
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;
    private final SimpUserRegistry simpUserRegistry;
    private final NotificationSender notificationSender;

    @MessageMapping("/chat.{room-id}")
    public void handleChat(@DestinationVariable("room-id") Long roomId, PublishedMessage message, Principal principal) throws Exception {
        CustomUserDetails customUserDetails = getUserDetails(principal);

        SubscribedMessage subscribedMessage = SubscribedMessage.builder()
                .type(MessageType.CHAT)
                .content(message.content())
                .senderId(customUserDetails.getId())
                .sentAt(LocalDateTime.now())
                .build();

        messagingTemplate.convertAndSend(String.format("/subscriber/chat.%d", roomId), subscribedMessage);

        chatService.saveChatMessage(new CreateChatMessageCommand(roomId, subscribedMessage.type(), subscribedMessage.senderId(), subscribedMessage.content(), subscribedMessage.sentAt()));

        Set<Long> subscribers = getSubscribersOfRoom(roomId);
        log.info("Now subscribers: {}", subscribers);
        notificationSender.sendChatMessageNotification(roomId, customUserDetails.getId(), message.content(), subscribers);
    }

    private CustomUserDetails getUserDetails(Principal principal) {
        CustomAuthenticationToken token = (CustomAuthenticationToken) principal;
        UserDetails userDetails = (UserDetails) token.getPrincipal();

        return (CustomUserDetails) userDetails;
    }

    private Set<Long> getSubscribersOfRoom(Long roomId) {
        String destination = "/subscriber/chat." + roomId;
        Set<Long> subscribedUsers = new HashSet<>();

        for (SimpUser user : simpUserRegistry.getUsers()) {
            for (SimpSession session : user.getSessions()) {
                for (SimpSubscription subscription : session.getSubscriptions()) {
                    if (destination.equals(subscription.getDestination())) {
                        subscribedUsers.add(Long.parseLong(user.getName()));
                    }
                }
            }
        }

        return subscribedUsers;
    }
}
