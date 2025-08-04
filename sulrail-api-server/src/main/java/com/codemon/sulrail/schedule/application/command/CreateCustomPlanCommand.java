package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateCustomPlanCommand(
        Long scheduleId,
        LocalDate date,
        LocalTime startTime,
        String title,
        String content,
        String address,
        Double latitude,
        Double longitude
) {
}
