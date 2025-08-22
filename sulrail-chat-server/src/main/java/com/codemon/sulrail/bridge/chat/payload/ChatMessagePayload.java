package com.codemon.sulrail.bridge.chat.payload;

import com.codemon.sulrail.chat.domain.MessageType;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ChatMessagePayload {
    private Long senderId;

    private Long chatRoomId;

    private String content;

    private MessageType type;

    @Builder
    public ChatMessagePayload(Long senderId, Long chatRoomId, String content, MessageType type) {
        this.senderId = senderId;
        this.chatRoomId = chatRoomId;
        this.content = content;
        this.type = type;
    }
}
