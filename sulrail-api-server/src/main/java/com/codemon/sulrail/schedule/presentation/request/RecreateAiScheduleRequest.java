package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.RecreateAiScheduleCommand;

public record RecreateAiScheduleRequest(
        Long scheduleId
) {
    public RecreateAiScheduleCommand toCommand() {
        return new RecreateAiScheduleCommand(scheduleId);
    }
}
