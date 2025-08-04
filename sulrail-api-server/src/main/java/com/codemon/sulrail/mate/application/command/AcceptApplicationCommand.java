package com.codemon.sulrail.mate.application.command;

public record AcceptApplicationCommand(
        Long mateId,
        Long mateRecruitmentId
) {
}
