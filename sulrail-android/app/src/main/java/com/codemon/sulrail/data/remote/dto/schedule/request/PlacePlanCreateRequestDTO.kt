package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime

data class PlacePlanCreateRequestDTO(

    @SerializedName("scheduleId")
    val scheduleId: Long,

    @SerializedName("placeId")
    val placeId: Long,

    @SerializedName("date")
    val date: LocalDate,

    @SerializedName("time")
    val time: LocalDateTime? = null,
)
