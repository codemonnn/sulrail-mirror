package com.codemon.sulrail.schedule.presentation.response;

import com.codemon.sulrail.schedule.application.result.CreateScheduleResult;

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
