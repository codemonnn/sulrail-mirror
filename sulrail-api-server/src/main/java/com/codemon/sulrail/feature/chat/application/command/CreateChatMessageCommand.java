package com.codemon.sulrail.feature.chat.application.command;

import com.codemon.sulrail.feature.chat.domain.MessageType;

import java.time.LocalDateTime;

public record CreateChatMessageCommand(
        Long ChatRoomId,
        MessageType type,
        Long senderId,
        String content,
        LocalDateTime sentAt
) {
}
