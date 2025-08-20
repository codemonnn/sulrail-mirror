package com.codemon.sulrail.feature.chat.application.result;

import com.codemon.sulrail.feature.chat.domain.ChatRoom;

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
