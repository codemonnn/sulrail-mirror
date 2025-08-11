package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.UpdateCustomPlanCommand;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record UpdateCustomPlanRequest(
        @NotNull(message = "Plan ID는 필수입니다")
        Long planId,
        LocalTime startTime,
        @NotNull(message = "제목은 필수입니다")
        String title,
        String content,
        String address,
        Double latitude,
        Double longitude
) {
    public UpdateCustomPlanCommand toCommand() {
        return new UpdateCustomPlanCommand(planId, startTime, title, content, address, latitude, longitude);
    }
}
