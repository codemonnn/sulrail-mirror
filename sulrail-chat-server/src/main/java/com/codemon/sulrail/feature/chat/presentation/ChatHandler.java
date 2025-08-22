package com.codemon.sulrail.feature.chat.presentation;

import com.codemon.sulrail.feature.chat.application.ChatService;
import com.codemon.sulrail.feature.chat.presentation.dto.ChatSendFrame;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatHandler {
    private final ChatService chatService;

    @MessageMapping("/chat.{room-id}")
    public void handleChat(@DestinationVariable("room-id") Long roomId, ChatSendFrame message, Principal principal) throws Exception {
        log.info("Chat Message STOMP Frame: {}", message);

        Long senderId = Long.parseLong(principal.getName());

        chatService.sendChatMessage(roomId, senderId, message.content());

        // TODO: 알림 서버에 전송
    }
}
