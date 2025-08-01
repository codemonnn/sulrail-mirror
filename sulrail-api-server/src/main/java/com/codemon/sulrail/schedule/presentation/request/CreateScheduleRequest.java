package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.CreateScheduleCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateScheduleRequest(
        @NotBlank(message = "제목은 필수입니다")
        String title,
        @NotNull(message = "시작일은 필수 입니다")
        LocalDate startDate,
        @NotNull(message = "종료일은 필수 입니다")
        LocalDate endDate
) {
    public CreateScheduleCommand toCommand() {
        return new CreateScheduleCommand(
                title,
                startDate,
                endDate
        );
    }
}
