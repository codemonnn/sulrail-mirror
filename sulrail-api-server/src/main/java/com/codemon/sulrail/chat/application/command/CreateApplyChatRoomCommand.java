package com.codemon.sulrail.chat.application.command;

public record CreateApplyChatRoomCommand(
        Long mateRecruitmentId,
        Long applierId
) {
}
