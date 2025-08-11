package com.codemon.sulrail.domain.entity.schedule

import java.time.LocalDate

data class ScheduleCreate(
    val title: String,
    val startDate: String,
    val endDate: String
)
