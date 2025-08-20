package com.codemon.sulrail.feature.chat.presentation.response;

import com.codemon.sulrail.feature.chat.application.result.SearchChatRoomResult;
import com.codemon.sulrail.feature.chat.domain.ChatRoomType;

import java.time.LocalDateTime;
import java.util.List;

public record SearchChatRoomResponse(
        Boolean success,
        List<ChatRoom> chatRooms
) {
    public static SearchChatRoomResponse from(SearchChatRoomResult result) {
        return new SearchChatRoomResponse(true, result.chatRooms().stream().map(ChatRoom::from).toList());
    }

    public record ChatRoom(
            Long id,
            String title,
            Integer unreadCount,
            ChatRoomType type,
            Boolean isHost,
            Boolean isMuted,
            String lastMessageContent,
            LocalDateTime lastMessageTime,
            Integer participantSize,
            List<String> images
    ) {
        public static ChatRoom from(SearchChatRoomResult.ChatRoomResult result) {
            return new ChatRoom(
                result.id(),
                result.title(),
                result.unreadCount(),
                result.chatRoomType(),
                result.isHost(),
                result.isMuted(),
                result.lastMessage(),
                result.lastMessageTime(),
                result.memberSize(),
                result.images()
            );
        }
    }
}
