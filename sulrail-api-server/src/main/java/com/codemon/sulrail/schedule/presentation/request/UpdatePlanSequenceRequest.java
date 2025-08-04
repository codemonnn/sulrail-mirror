package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.UpdatePlanSequenceCommand;
import com.codemon.sulrail.schedule.application.option.PlanDirection;
import jakarta.validation.constraints.NotNull;

public record UpdatePlanSequenceRequest(
        @NotNull(message = "플랜 ID는 필수입니다")
        Long planId,
        Long anchorPlanId,
        PlanDirection direction
) {
    public UpdatePlanSequenceCommand toCommand() {
        return new UpdatePlanSequenceCommand(
                planId,
                anchorPlanId,
                direction
        );
    }
}
