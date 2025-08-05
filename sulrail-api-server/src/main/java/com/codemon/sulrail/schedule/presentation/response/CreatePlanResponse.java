package com.codemon.sulrail.schedule.presentation.response;

import com.codemon.sulrail.schedule.application.result.CreateCustomPlanResult;
import com.codemon.sulrail.schedule.application.result.CreatePlacePlanResult;
import com.codemon.sulrail.schedule.application.result.CreateTrainPlanResult;

public record CreatePlanResponse(
        Boolean success,
        Long planId
) {
    public static CreatePlanResponse from(CreatePlacePlanResult result) {
        return new CreatePlanResponse(
                true,
                result.planId()
        );
    }

    public static CreatePlanResponse from(CreateCustomPlanResult result) {
        return new CreatePlanResponse(
                true,
                result.planId()
        );
    }

    public static CreatePlanResponse from(CreateTrainPlanResult result) {
        return new CreatePlanResponse(
                true,
                result.planId()
        );
    }
}
