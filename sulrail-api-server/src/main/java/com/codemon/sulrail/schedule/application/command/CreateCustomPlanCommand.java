package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDate;

public record CreateCustomPlanCommand(
        Long scheduleId,
        LocalDate date,
        String title,
        String content,
        String address,
        Double latitude,
        Double longitude
) {
}
