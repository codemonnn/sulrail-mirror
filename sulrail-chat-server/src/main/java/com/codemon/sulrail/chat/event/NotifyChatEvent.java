package com.codemon.sulrail.chat.event;

import com.codemon.sulrail.chat.domain.MessageType;

public record NotifyChatEvent(
        Long roomId,
        Long senderId,
        String content,
        MessageType type
) {
}
