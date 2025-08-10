package com.codemon.sulrail.domain.entity.schedule.plan

import java.time.LocalDate
import java.time.LocalDateTime

data class PlacePlanCreate(
    val scheduleId: Long,
    val placeId: Long,
    val date: LocalDate,
    val startTime: LocalDateTime? = null
)