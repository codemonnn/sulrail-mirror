package com.codemon.sulrail.schedule.presentation.response;

import com.codemon.sulrail.schedule.application.result.CreateAiScheduleResult;

public record CreateAiScheduleResponse(
        Boolean success,
        String aiCreationId
) {
    public static CreateAiScheduleResponse from(CreateAiScheduleResult result) {
        return new CreateAiScheduleResponse(true, result.aiCreationId());
    }
}
