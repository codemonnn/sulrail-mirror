package com.codemon.sulrail.feature.mate.application.command;

public record AcceptApplicationCommand(
        Long mateId,
        Long mateRecruitmentId
) {
}
