package com.codemon.sulrail.feature.schedule.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.schedule.application.command.CreateTrainPlanCommand;
import com.codemon.sulrail.feature.schedule.application.option.TrainType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateTrainPlanRequest(
        @NotNull(message = "스케줄 ID는 필수입니다")
        Long scheduleId,
        @NotNull(message = "기차 타입은 필수입니다")
        String grade,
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
        if (arriveTime.isBefore(departTime) || arriveTime.isAfter(departTime.plusDays(1))) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_TRAIN_ARRIVE_TIME);
        }
    }

    public CreateTrainPlanCommand toCommand() {
        return new CreateTrainPlanCommand(
                scheduleId,
                TrainType.getByGrade(grade)
                        .orElseThrow(() -> new SulrailException(ScheduleErrorCode.BAD_REQUEST_TRAIN_GRADE)),
                startStationId,
                endStationId,
                departTime,
                arriveTime
        );
    }
}
