package com.codemon.sulrail.schedule.application.util;

import java.time.LocalDate;
import java.time.LocalTime;

public record RecommendedPlacePlan(
        Long placeId,
        LocalDate date,
        LocalTime startTime
) {
}
