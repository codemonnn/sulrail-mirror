package com.codemon.sulrail.feature.schedule.application.command;

import java.time.LocalDate;

public record CreateScheduleCommand (
        String title,
        LocalDate startDate,
        LocalDate endDate
) {
}
