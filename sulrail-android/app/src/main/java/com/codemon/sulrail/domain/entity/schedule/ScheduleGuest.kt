package com.codemon.sulrail.domain.entity.schedule

import java.time.LocalDate

data class ScheduleGuest(
    val scheduleId: Long,
    val date: LocalDate,
)
