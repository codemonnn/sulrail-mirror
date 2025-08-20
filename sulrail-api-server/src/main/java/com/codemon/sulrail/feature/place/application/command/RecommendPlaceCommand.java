package com.codemon.sulrail.feature.place.application.command;

import java.time.LocalDate;

public record RecommendPlaceCommand (
        Long scheduleId,
        LocalDate date
) {
}
