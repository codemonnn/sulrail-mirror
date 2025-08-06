package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class TrainPlanDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("trainType")
    val trainType: String,

    @SerializedName("departureStation")
    val departureStation: StationDTO,

    @SerializedName("arrivalStation")
    val arrivalStation: StationDTO,

    @SerializedName("departureTime")
    val departureTime: LocalDateTime,

    @SerializedName("arrivalTime")
    val arrivalTime: LocalDateTime
)