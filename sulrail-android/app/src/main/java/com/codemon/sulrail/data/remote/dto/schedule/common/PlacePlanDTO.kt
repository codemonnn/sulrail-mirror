package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class PlacePlanDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: LocalDate,

    @SerializedName("startTime")
    val startTime: LocalTime? = null,

    @SerializedName("place")
    val place: PlaceDTO
)