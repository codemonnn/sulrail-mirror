package com.codemon.sulrail.chat.application.result;

import com.codemon.sulrail.chat.domain.ChatRoom;

import java.util.List;

public record SearchChatRoomIdsResult(
        List<Long> chatRoomIds
) {
    public static SearchChatRoomIdsResult of(List<ChatRoom> chatRooms) {
        return new SearchChatRoomIdsResult(
                chatRooms.stream()
                        .map(ChatRoom::getId)
                        .toList()
        );
    }
}
