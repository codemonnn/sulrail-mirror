package com.codemon.sulrail.feature.chat.presentation.request;

import com.codemon.sulrail.feature.chat.application.command.EditChatRoomCommand;
import jakarta.validation.constraints.NotNull;

public record EditChatRoomRequest(
        @NotNull(message = "제목은 필수입니다")
        String title
) {
    public EditChatRoomCommand toCommand(Long id) {
        return new EditChatRoomCommand(id, title);
    }
}
