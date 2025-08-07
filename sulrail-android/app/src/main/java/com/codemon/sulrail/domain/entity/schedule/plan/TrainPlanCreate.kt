package com.codemon.sulrail.domain.entity.schedule.plan

data class TrainPlanCreate(
    val scheduleId: Long,
    val trainType: String,
    val startStationId: Long,
    val endStationId: Long,
    val departTime: String,
    val arriveTime: String
)