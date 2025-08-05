package com.codemon.sulrail.chat.application.command;

public record InviteMateRoomCommand(
        Long mateRecruitmentId,
        Long guestId
) {
}
