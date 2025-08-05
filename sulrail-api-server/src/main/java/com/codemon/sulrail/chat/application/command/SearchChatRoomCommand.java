package com.codemon.sulrail.chat.application.command;

import com.codemon.sulrail.chat.domain.ChatRoomType;

public record SearchChatRoomCommand(
        ChatRoomType chatRoomType
) {
    public static SearchChatRoomCommand of(String type) {
        return new SearchChatRoomCommand(ChatRoomType.of(type).orElse(null));
    }
}
