package com.codemon.sulrail.data.remote.dto.place.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDate


data class PlaceAiRecommendGetRequestDTO(
    @SerializedName("schedule-id")
    val scheduleId: Long,

    @SerializedName("date")
    val date: LocalDate
)
