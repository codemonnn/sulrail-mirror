package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.DeleteScheduleCommand;
import jakarta.validation.constraints.NotNull;

public record DeleteScheduleRequest (
        @NotNull(message = "스케줄 ID는 필수입니다")
        Long scheduleId
)
{
    public DeleteScheduleCommand toCommand() {
        return new DeleteScheduleCommand(scheduleId);
    }
}
