package com.codemon.sulrail.domain.entity.schedule.place

import java.time.LocalTime

data class Place(
    val placeId: Long,
    val name: String,
    val firstCategory: String,
    val secondCategory: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)