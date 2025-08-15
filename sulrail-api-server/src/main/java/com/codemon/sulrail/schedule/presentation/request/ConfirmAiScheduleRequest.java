package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.ConfirmAiScheduleCommand;
import jakarta.validation.constraints.NotNull;

public record ConfirmAiScheduleRequest(
        @NotNull(message = "확정하려는 스케줄 ID는 필수입니다")
        String aiCreationId
) {
    public ConfirmAiScheduleCommand toCommand() {
        return new ConfirmAiScheduleCommand(aiCreationId);
    }
}
