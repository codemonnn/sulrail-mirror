package com.codemon.sulrail.domain.entity.schedule

import com.codemon.sulrail.domain.model.CompanionType
import com.codemon.sulrail.domain.model.ScheduleStyle
import com.codemon.sulrail.domain.model.TravelTheme
import java.time.LocalDate

data class ScheduleAiCreate(
    val title: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val regionCodes: List<String>,
    val selectedTheme: TravelTheme,
    val companionType: CompanionType,
    val scheduleStyle: ScheduleStyle
)