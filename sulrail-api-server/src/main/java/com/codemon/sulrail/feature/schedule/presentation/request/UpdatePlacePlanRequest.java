package com.codemon.sulrail.feature.schedule.presentation.request;

import com.codemon.sulrail.feature.schedule.application.command.UpdatePlacePlanCommand;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record UpdatePlacePlanRequest(
        @NotNull(message = "플랜 ID는 필수입니다")
        Long planId,
        LocalTime startTime
) {
    public UpdatePlacePlanCommand toCommand() {
        return new UpdatePlacePlanCommand(planId, startTime);
    }
}
