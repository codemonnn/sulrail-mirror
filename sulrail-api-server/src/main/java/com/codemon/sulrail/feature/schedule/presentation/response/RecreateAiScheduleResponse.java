package com.codemon.sulrail.feature.schedule.presentation.response;

import com.codemon.sulrail.feature.schedule.application.result.RecreateAiScheduleResult;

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
