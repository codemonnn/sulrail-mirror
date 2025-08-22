package com.codemon.sulrail.external.messaging.application.event;

import com.codemon.sulrail.feature.chat.domain.MessageType;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ChatMessageEvent {
    private Long senderId;

    private Long chatRoomId;

    private String content;

    private MessageType type;

    @Builder
    public ChatMessageEvent(Long senderId, Long chatRoomId, String content, MessageType type) {
        this.senderId = senderId;
        this.chatRoomId = chatRoomId;
        this.content = content;
        this.type = type;
    }
}
