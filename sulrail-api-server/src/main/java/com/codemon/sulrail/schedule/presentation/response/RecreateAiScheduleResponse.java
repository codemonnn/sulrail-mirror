package com.codemon.sulrail.schedule.presentation.response;

import com.codemon.sulrail.schedule.application.result.RecreateAiScheduleResult;

public record RecreateAiScheduleResponse(
        Boolean success,
        String aiCreationId
) {
    public static RecreateAiScheduleResponse from(RecreateAiScheduleResult result) {
        return new RecreateAiScheduleResponse(
                true,
                result.aiCreationId()
        );
    }
}
