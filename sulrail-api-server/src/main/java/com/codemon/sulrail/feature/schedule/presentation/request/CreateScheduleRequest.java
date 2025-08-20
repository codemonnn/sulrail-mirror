package com.codemon.sulrail.feature.schedule.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.schedule.application.command.CreateScheduleCommand;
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
    public CreateScheduleRequest {
        if (startDate.isAfter(endDate)) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_START_AFTER_END);
        }
    }

    public CreateScheduleCommand toCommand() {
        return new CreateScheduleCommand(
                title,
                startDate,
                endDate
        );
    }
}
