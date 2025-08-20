package com.codemon.sulrail.feature.schedule.application.command;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreatePlacePlanCommand(
        Long scheduleId,
        Long placeId,
        LocalDate date,
        LocalTime startTime
) {
}
