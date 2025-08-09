package com.codemon.sulrail.train.application.command;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GetTrainRoutesCommand(
        String depPlaceCode,
        String arrPlaceCode,
        LocalDate depDate,
        Integer size,
        LocalDateTime lastDepPlanTime,
        Integer lastTrainNo
) {
    public Pageable toPageable() {
        int s = (this.size == null || this.size < 1) ? 20 : this.size;
        return PageRequest.of(0, s);
    }
}
