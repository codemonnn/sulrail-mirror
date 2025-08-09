package com.codemon.sulrail.chat.application.command;

public record EditChatRoomCommand(
        Long id,
        String title
) {
}
