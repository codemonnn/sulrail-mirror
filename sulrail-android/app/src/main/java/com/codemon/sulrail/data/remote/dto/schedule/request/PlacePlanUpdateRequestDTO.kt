package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class PlacePlanUpdateRequestDTO(
    @SerializedName("planId")
    val planId: Long,

    @SerializedName("startTime")
    val startTime: LocalDateTime? = null
)
