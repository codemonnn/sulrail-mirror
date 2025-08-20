package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreatePlacePlanCommand(
        Long scheduleId,
        Long placeId,
        LocalDate date,
        LocalTime startTime
) {
}
