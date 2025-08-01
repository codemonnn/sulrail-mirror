package com.codemon.sulrail.schedule.application.command;

import java.time.LocalDate;

public record CreateScheduleCommand (
        String title,
        LocalDate startDate,
        LocalDate endDate
) {
    public CreateScheduleCommand {
        if (startDate.isAfter(endDate)) {
            // TODO: 커스텀 예외
            throw new RuntimeException();
        }
    }
}
