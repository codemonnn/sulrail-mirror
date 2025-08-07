package com.codemon.sulrail.domain.entity.schedule.plan

import java.time.LocalDate
import java.time.LocalDateTime

data class CustomPlanCreate(
    val scheduleId: Long,
    val date: LocalDate,
    val startTime: LocalDateTime? = null,
    val title: String,
    val content: String? = null,
    val address: String? = null
)