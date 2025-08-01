package com.codemon.sulrail.domain.entity

data class Station(
    val stationId: Long,
    val regionCode: Long,
    val code: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val image: String
)
