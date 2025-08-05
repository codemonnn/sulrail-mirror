package com.codemon.sulrail.chat.persistencce.po;

import com.codemon.sulrail.chat.domain.ChatRoomType;

import java.time.LocalDateTime;
import java.util.List;

public record ChatRoomPo(
        ChatRoom chatRoom,
        List<String> images
) {
    public record ChatRoom(
            Long id,
            String title,
            ChatRoomType chatRoomType,
            Boolean isHost,
            Boolean isMuted,
            Integer unreadCount,
            String lastMessageContent,
            LocalDateTime lastMessageTime
    ) {}
}
