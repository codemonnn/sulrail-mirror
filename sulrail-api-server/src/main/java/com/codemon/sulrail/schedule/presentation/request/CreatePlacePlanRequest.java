package com.codemon.sulrail.schedule.presentation.request;


import com.codemon.sulrail.schedule.application.command.CreatePlacePlanCommand;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record CreatePlacePlanRequest(
        @NotNull(message = "스케줄 ID는 필수입니다")
        Long scheduleId,
        @NotNull(message = "플레이스 ID는 필수입니다")
        Long placeId,
        @NotNull(message = "스케줄을 추가할 날짜는 필수 입니다")
        LocalDate date,
        LocalTime startTime
) {
    public CreatePlacePlanCommand toCommand() {
        return new CreatePlacePlanCommand(
                scheduleId,
                placeId,
                date,
                startTime
        );
    }
}
