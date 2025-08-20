package com.codemon.sulrail.schedule.application.command;

import com.codemon.sulrail.schedule.application.option.PlanDirection;

public record UpdatePlanSequenceCommand(
        Long planId,
        Long anchorPlanId,
        PlanDirection direction
) {
}
