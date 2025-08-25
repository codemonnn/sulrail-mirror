package com.codemon.sulrail.bridge.chat.event;

import com.codemon.sulrail.chat.domain.MessageType;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ChatReceiveEvent(
        Long roomId,
        Long senderId,
        String content,
        LocalDateTime sentAt,
        MessageType type
) {
}
