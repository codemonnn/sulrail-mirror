package com.codemon.sulrail.chat.presentation.dto;

import com.codemon.sulrail.chat.domain.MessageType;

import java.time.LocalDateTime;

public record ChatReceiveFrame(
        Long senderId,
        String content,
        LocalDateTime sentAt,
        MessageType type
) {
}
