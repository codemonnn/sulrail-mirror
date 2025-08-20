package com.codemon.sulrail.feature.schedule.application.command;

import java.time.LocalTime;

public record UpdateCustomPlanCommand(
        Long id,
        LocalTime startTime,
        String title,
        String content,
        String address
) {
}
