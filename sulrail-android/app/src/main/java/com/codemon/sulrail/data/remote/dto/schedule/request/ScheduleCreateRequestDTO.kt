package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class ScheduleCreateRequestDTO(
    @SerializedName("title")
    val title: String,

    @SerializedName("startDate")
    val startDate: LocalDateTime,

    @SerializedName("endDate")
    val endDate: LocalDateTime
)
