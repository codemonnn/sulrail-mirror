package com.codemon.sulrail.domain.entity.place

import java.time.LocalTime

data class Place(
    val id: Long,
    val name: String,
    val firstCategory: String,
    val secondCategory: String,
    val address: String,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val latitude: Double,
    val longitude: Double
)