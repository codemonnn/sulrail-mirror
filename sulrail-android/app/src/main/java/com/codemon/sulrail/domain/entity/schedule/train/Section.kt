package com.codemon.sulrail.domain.entity.schedule.train

import java.time.LocalTime

data class Section(
    val stationId: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val departureTime: LocalTime?  // 출발역에만 의미 있음, 도착역은 null 가능
)