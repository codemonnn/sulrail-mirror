package com.codemon.sulrail.data.remote.dto.schedule

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class PlacePlanDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: LocalDateTime,

    @SerializedName("place")
    val place: PlaceDTO
)