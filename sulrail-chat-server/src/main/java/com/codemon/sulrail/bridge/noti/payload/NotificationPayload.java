package com.codemon.sulrail.bridge.noti.payload;

import com.codemon.sulrail.chat.domain.MessageType;
import lombok.Builder;

@Builder
public record NotificationPayload(
        Long senderId,
        Long chatRoomId,
        String content,
        MessageType type
) {
}
