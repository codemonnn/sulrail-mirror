package com.codemon.sulrail.schedule.application.command;

import com.codemon.sulrail.schedule.application.option.CompanionType;
import com.codemon.sulrail.schedule.application.option.ScheduleStyle;
import com.codemon.sulrail.schedule.application.option.TravelTheme;
import com.codemon.sulrail.schedule.domain.AiCreation;

import java.time.LocalDate;
import java.util.List;

public record CreateAiScheduleCommand(
        String title,
        LocalDate start,
        LocalDate end,
        List<String> codes,
        TravelTheme travelTheme,
        CompanionType companionType,
        ScheduleStyle scheduleStyle
) {
}
