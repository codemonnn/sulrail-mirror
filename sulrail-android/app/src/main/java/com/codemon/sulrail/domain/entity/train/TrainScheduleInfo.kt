package com.codemon.sulrail.domain.entity.train

data class TrainScheduleInfo(
    val trainSchedule: List<TrainSchedule>,
    val totalCount: Int,
    val pageNo: Int,
    val numOfRows: Int
)