package com.codemon.sulrail.feature.chat.application.command;

import java.time.LocalDateTime;

public record SearchChatMessageCommand(
        Long chatRoomId,
        LocalDateTime lastSentAt,
        Integer size
) {
    public SearchChatMessageCommand(Long chatRoomId, LocalDateTime lastSentAt, Integer size) {
        this.chatRoomId = chatRoomId;
        this.lastSentAt = lastSentAt == null ? LocalDateTime.now() : lastSentAt;
        this.size = size == null ? 30 : size;
    }
}
