package com.codemon.sulrail.chat.presentation;

import com.codemon.sulrail.bridge.chat.event.ChatReceiveEvent;
import com.codemon.sulrail.chat.presentation.dto.ChatReceiveFrame;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatSocketSender {
    private final SimpMessagingTemplate messagingTemplate;

    @Async
    @EventListener
    public void sendChatFrame(ChatReceiveEvent event) {
        ChatReceiveFrame frame = new ChatReceiveFrame(
                event.senderId(),
                event.content(),
                event.sentAt(),
                event.type()
        );

        messagingTemplate.convertAndSend(String.format("/subscriber/chat.%d", event.roomId()), frame);
    }
}
