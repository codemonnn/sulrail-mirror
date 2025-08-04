package com.codemon.sulrail.data.remote.dto.schedule

import com.google.gson.annotations.SerializedName
import java.time.LocalTime

data class SectionDTO(
    @SerializedName("stationId")
    val stationId: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("departureTime")
    val departureTime: LocalTime
)