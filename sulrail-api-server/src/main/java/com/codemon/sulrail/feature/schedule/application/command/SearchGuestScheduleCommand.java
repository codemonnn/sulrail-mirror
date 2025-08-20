package com.codemon.sulrail.feature.schedule.application.command;

import java.time.LocalDate;

public record SearchGuestScheduleCommand(
        Long scheduleId,
        LocalDate date
) {
}
