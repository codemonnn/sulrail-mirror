package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDateTime;

public record CreatePlacePlanCommand(
        Long scheduleId,
        Long placeId,
        LocalDateTime date
) {
}
