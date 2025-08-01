package com.codemon.sulrail.schedule.application.command;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;

import java.time.LocalDate;

public record CreateScheduleCommand (
        String title,
        LocalDate startDate,
        LocalDate endDate
) {
    public CreateScheduleCommand {
        if (startDate.isAfter(endDate)) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_START_AFTER_END);
        }
    }
}
