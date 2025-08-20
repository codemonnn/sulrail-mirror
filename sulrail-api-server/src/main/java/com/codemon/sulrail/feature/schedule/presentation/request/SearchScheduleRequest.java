package com.codemon.sulrail.feature.schedule.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.schedule.application.command.SearchScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.option.ScheduleSort;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SearchScheduleRequest(
        LocalDate start,
        LocalDate end,
        ScheduleSort sortKey,
        LocalDateTime lastCreatedAt,
        LocalDate lastEndDate,
        Integer size
) {
    public SearchScheduleRequest {
        if (start != null && end != null && start.isAfter(end)) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_START_AFTER_END);
        }
    }

    public SearchScheduleCommand toCommand() {
        return new SearchScheduleCommand(start, end, sortKey, lastCreatedAt, lastEndDate, size);
    }
}
