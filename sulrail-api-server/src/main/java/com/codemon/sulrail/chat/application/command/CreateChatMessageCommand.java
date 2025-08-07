package com.codemon.sulrail.chat.application.command;

import com.codemon.sulrail.chat.domain.MessageType;

import java.time.LocalDateTime;

public record CreateChatMessageCommand(
        Long ChatRoomId,
        MessageType type,
        Long senderId,
        String content,
        LocalDateTime sentAt
) {
}
