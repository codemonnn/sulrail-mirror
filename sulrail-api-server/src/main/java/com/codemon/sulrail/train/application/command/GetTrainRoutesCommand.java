package com.codemon.sulrail.train.application.command;

import java.time.LocalDate;

public record GetTrainRoutesCommand(
        String depPlaceCode,
        String arrPlaceCode,
        LocalDate depDate,
        Integer pageNo
) {

}
