package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDate;

public record SearchGuestScheduleCommand(
        Long scheduleId,
        LocalDate date
) {
}
