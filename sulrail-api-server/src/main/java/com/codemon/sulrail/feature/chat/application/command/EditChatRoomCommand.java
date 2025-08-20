package com.codemon.sulrail.feature.chat.application.command;

public record EditChatRoomCommand(
        Long id,
        String title
) {
}
