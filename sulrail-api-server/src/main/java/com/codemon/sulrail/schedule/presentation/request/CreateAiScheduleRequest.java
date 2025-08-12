package com.codemon.sulrail.schedule.presentation.request;

import com.codemon.sulrail.schedule.application.command.CreateAiScheduleCommand;
import com.codemon.sulrail.schedule.application.option.CompanionType;
import com.codemon.sulrail.schedule.application.option.ScheduleStyle;
import com.codemon.sulrail.schedule.application.option.TravelTheme;

import java.time.LocalDate;
import java.util.List;

public record CreateAiScheduleRequest (
        String title,
        LocalDate start,
        LocalDate end,
        List<String> codes,
        TravelTheme travelTheme,
        CompanionType companionType,
        ScheduleStyle scheduleStyle
) {
    public CreateAiScheduleCommand toCommand() {
        return new CreateAiScheduleCommand(
                this.title,
                this.start,
                this.end,
                this.codes,
                this.travelTheme,
                this.companionType,
                this.scheduleStyle
        );
    }
}
