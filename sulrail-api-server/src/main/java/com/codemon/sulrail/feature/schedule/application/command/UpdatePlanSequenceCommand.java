package com.codemon.sulrail.feature.schedule.application.command;

import com.codemon.sulrail.feature.schedule.application.option.PlanDirection;

public record UpdatePlanSequenceCommand(
        Long planId,
        Long anchorPlanId,
        PlanDirection direction
) {
}
