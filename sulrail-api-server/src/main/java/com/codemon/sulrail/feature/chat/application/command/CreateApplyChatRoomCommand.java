package com.codemon.sulrail.feature.chat.application.command;

public record CreateApplyChatRoomCommand(
        Long mateRecruitmentId,
        Long applierId
) {
}
