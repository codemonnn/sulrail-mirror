package com.codemon.sulrail.feature.schedule.presentation.request;

import com.codemon.sulrail.feature.schedule.application.command.RecreateAiScheduleCommand;
import jakarta.validation.constraints.NotNull;

public record RecreateAiScheduleRequest(
        @NotNull(message = "재생성 하려는 aiCreation ID는 필수입니다")
        String aiCreationId
) {
    public RecreateAiScheduleCommand toCommand() {
        return new RecreateAiScheduleCommand(aiCreationId);
    }
}
