package com.codemon.sulrail.schedule.presentation.response;

import com.codemon.sulrail.schedule.application.result.ConfirmAiScheduleResult;

public record ConfirmAiScheduleResponse(
        Boolean success,
        Long scheduleId
) {
    public static ConfirmAiScheduleResponse from(ConfirmAiScheduleResult result) {
        return new ConfirmAiScheduleResponse(true, result.scheduleId());
    }
}
