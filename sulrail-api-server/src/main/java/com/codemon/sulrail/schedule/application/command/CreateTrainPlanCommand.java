package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateTrainPlanCommand(
        Long scheduleId,
        LocalDate date,
        Long startStationId,
        Long endStationId,
        LocalDateTime departTime,
        LocalDateTime arriveTime
) {
}
