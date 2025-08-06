package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class PlanToPlanTravelTimeRequestDTO(
    @SerializedName("from")
    val from: Long,

    @SerializedName("to")
    val to: Long
)
