package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDateTime;

public record CreateCustomPlanCommand(
        Long scheduleId,
        LocalDateTime date,
        String title,
        String content,
        String address,
        Double latitude,
        Double longitude
) {
}
