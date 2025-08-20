package com.codemon.sulrail.feature.schedule.application.command;

import com.codemon.sulrail.feature.schedule.application.option.TrainType;

import java.time.LocalDateTime;

public record CreateTrainPlanCommand(
        Long scheduleId,
        TrainType trainType,
        Long startStationId,
        Long endStationId,
        LocalDateTime departTime,
        LocalDateTime arriveTime
) {
}
