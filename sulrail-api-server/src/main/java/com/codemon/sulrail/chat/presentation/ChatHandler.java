package com.codemon.sulrail.chat.presentation;

import com.codemon.sulrail.chat.application.ChatService;
import com.codemon.sulrail.chat.application.command.CreateChatMessageCommand;
import com.codemon.sulrail.chat.domain.MessageType;
import com.codemon.sulrail.chat.presentation.dto.PublishedMessage;
import com.codemon.sulrail.chat.presentation.dto.SubscribedMessage;
import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import com.codemon.sulrail.security.config.CustomAuthenticationToken;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatHandler {
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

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
    }

    private CustomUserDetails getUserDetails(Principal principal) {
        CustomAuthenticationToken token = (CustomAuthenticationToken) principal;
        UserDetails userDetails = (UserDetails) token.getPrincipal();

        return (CustomUserDetails) userDetails;
    }
}
