package com.codemon.sulrail.feature.train.presentation.request;

import com.codemon.sulrail.feature.train.application.command.GetTrainRoutesCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GetTrainRouteRequest(
        @NotBlank(message = "출발역 코드는 필수 입력값입니다.")
        String depPlaceCode,
        @NotBlank(message = "도착역 코드는 필수 입력값입니다.")
        String arrPlaceCode,
        @NotNull(message = "출발일은 필수 입력값입니다.")
        LocalDate depDate,
        Integer size,
        LocalDateTime lastDepPlanTime,
        Integer lastTrainNo
) {
    public GetTrainRoutesCommand toCommand() {
        return new GetTrainRoutesCommand(
                depPlaceCode,
                arrPlaceCode,
                depDate,
                size,
                lastDepPlanTime,
                lastTrainNo
        );
    }
}
