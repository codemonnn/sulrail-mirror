package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.schedule.application.command.CreateTrainPlanCommand;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateTrainPlanRequest(
        @NotNull(message = "스케줄 ID는 필수입니다")
        Long scheduleId,
        @NotNull(message = "날짜는 필수입니다")
        LocalDate date,
        @NotNull(message = "출발역 ID는 필수입니다")
        Long startStationId,
        @NotNull(message = "도착역 ID는 필수입니다")
        Long endStationId,
        @NotNull(message = "출발 시간은 필수입니다")
        LocalDateTime departTime,
        @NotNull(message = "도착 시간은 필수입니다")
        LocalDateTime arriveTime
) {
    public CreateTrainPlanRequest{
        if (!date.isEqual(departTime.toLocalDate())) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_TRAIN_DEPART_TIME);
        }
        if (arriveTime.isBefore(departTime) || arriveTime.toLocalDate().isAfter(date.plusDays(1))) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_TRAIN_ARRIVE_TIME);
        }
    }

    public CreateTrainPlanCommand toCommand() {
        return new CreateTrainPlanCommand(
                scheduleId,
                date,
                startStationId,
                endStationId,
                departTime,
                arriveTime
        );
    }
}
