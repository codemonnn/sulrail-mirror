package com.codemon.sulrail.feature.chat.application.command;

public record InviteMateRoomCommand(
        Long mateRecruitmentId,
        Long guestId
) {
}
