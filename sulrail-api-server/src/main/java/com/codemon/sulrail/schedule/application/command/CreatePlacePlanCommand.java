package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDate;

public record CreatePlacePlanCommand(
        Long scheduleId,
        Long placeId,
        LocalDate date
) {
}
