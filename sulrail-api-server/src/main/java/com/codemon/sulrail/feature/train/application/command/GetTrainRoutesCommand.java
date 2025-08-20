package com.codemon.sulrail.feature.train.application.command;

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

}
