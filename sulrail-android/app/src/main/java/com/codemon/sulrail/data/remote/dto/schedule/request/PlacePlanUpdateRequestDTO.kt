package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class PlacePlanUpdateRequestDTO(
    @SerializedName("planId")
    val planId: Long,

    @SerializedName("startTime")
    val startTime: String? = null
)
