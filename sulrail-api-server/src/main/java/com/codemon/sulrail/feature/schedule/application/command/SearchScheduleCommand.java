package com.codemon.sulrail.feature.schedule.application.command;

import com.codemon.sulrail.feature.schedule.application.option.ScheduleSort;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SearchScheduleCommand(
        LocalDate start,
        LocalDate end,
        ScheduleSort sortKey,
        LocalDateTime lastCreatedAt,
        LocalDate lastEndDate,
        Integer size
) {
    public SearchScheduleCommand(
            LocalDate start,
            LocalDate end,
            ScheduleSort sortKey,
            LocalDateTime lastCreatedAt,
            LocalDate lastEndDate,
            Integer size
    ) {
        this.start = start;
        this.end = end;
        this.sortKey = sortKey == null ? ScheduleSort.END_DATE_ASC : sortKey;
        this.lastCreatedAt = lastCreatedAt;
        this.lastEndDate = lastEndDate;
        this.size = size == null ? 8 : size;
    }
}
