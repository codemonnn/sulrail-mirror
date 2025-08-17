package com.codemon.sulrail.domain.entity.train

data class TrainScheduleInfo(
    val trainSchedule: List<TrainSchedule>,
    val hasNext: Boolean
)