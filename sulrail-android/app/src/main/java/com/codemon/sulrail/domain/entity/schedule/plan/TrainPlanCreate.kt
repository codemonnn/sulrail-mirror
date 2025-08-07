package com.codemon.sulrail.domain.entity.schedule.plan

import java.time.LocalDateTime

data class TrainPlanCreate(
    val scheduleId: Long,
    val trainType: String,
    val startStationId: Long,
    val endStationId: Long,
    val departTime: LocalDateTime,
    val arriveTime: LocalDateTime
)