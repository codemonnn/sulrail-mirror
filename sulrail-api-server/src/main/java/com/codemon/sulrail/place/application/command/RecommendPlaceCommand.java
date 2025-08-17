package com.codemon.sulrail.place.application.command;

import java.time.LocalDate;

public record RecommendPlaceCommand (
        Long scheduleId,
        LocalDate date
) {
}
