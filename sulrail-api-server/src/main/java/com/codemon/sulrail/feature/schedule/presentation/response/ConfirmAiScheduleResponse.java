package com.codemon.sulrail.feature.schedule.presentation.response;

import com.codemon.sulrail.feature.schedule.application.result.ConfirmAiScheduleResult;

public record ConfirmAiScheduleResponse(
        Boolean success,
        Long scheduleId
) {
    public static ConfirmAiScheduleResponse from(ConfirmAiScheduleResult result) {
        return new ConfirmAiScheduleResponse(true, result.scheduleId());
    }
}
