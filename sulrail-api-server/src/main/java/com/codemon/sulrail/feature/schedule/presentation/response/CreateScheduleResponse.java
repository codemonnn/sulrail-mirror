package com.codemon.sulrail.feature.schedule.presentation.response;

import com.codemon.sulrail.feature.schedule.application.result.CreateScheduleResult;

public record CreateScheduleResponse(
        Boolean success,
        Long scheduleId
) {
    public static CreateScheduleResponse from(CreateScheduleResult result) {
        return new CreateScheduleResponse(
                true,
                result.scheduleId()
        );
    }
}
