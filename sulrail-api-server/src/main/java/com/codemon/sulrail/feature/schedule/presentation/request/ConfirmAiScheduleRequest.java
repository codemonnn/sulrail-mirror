package com.codemon.sulrail.feature.schedule.presentation.request;

import com.codemon.sulrail.feature.schedule.application.command.ConfirmAiScheduleCommand;
import jakarta.validation.constraints.NotNull;

public record ConfirmAiScheduleRequest(
        @NotNull(message = "재생성 하려는 aiCreation ID는 필수입니다")
        String aiCreationId
) {
    public ConfirmAiScheduleCommand toCommand() {
        return new ConfirmAiScheduleCommand(aiCreationId);
    }
}
