package com.codemon.sulrail.domain.entity.schedule.train

import java.time.LocalTime

data class Station(
    val stationId: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double
)