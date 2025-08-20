package com.codemon.sulrail.feature.chat.presentation.dto;

import com.codemon.sulrail.feature.chat.domain.MessageType;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record SubscribedMessage(
        MessageType type,
        Long senderId,
        String content,
        LocalDateTime sentAt
) {
}
