package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.RecreateAiScheduleCommand;

public record RecreateAiScheduleRequest(
        String aiCreationId
) {
    public RecreateAiScheduleCommand toCommand() {
        return new RecreateAiScheduleCommand(aiCreationId);
    }
}
