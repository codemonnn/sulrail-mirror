package com.codemon.sulrail.feature.schedule.application.command;

import java.time.LocalTime;

public record UpdatePlacePlanCommand(
        Long planId,
        LocalTime startTime
) {
}
