package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDateTime;

public record CreateTrainPlanCommand(
        Long scheduleId,
        Long startStationId,
        Long endStationId,
        LocalDateTime departTime,
        LocalDateTime arriveTime
) {
}
