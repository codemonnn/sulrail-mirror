package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.CreateCustomPlanCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateCustomPlanRequest(
        @NotNull(message = "스케줄 ID는 필수입니다")
        Long scheduleId,
        @NotNull(message = "커스텀 일자는 필수입니다")
        LocalDate date,
        LocalTime startTime,
        @NotBlank(message = "타이틀은 필수입니다")
        String title,
        String content,
        String address,
        Double latitude,
        Double longitude
) {
    public CreateCustomPlanCommand toCommand() {
        return new CreateCustomPlanCommand(
                scheduleId,
                date,
                startTime,
                title,
                content,
                address,
                latitude,
                longitude
        );
    }
}
