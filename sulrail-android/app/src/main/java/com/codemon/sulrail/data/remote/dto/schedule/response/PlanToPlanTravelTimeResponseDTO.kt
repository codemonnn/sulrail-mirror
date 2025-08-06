package com.codemon.sulrail.data.remote.dto.schedule.response

import com.google.gson.annotations.SerializedName

data class PlanToPlanTravelTimeResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("walkTime")
    val walkTime: Int? = null,

    @SerializedName("busTime")
    val busTime: Int? = null,

    @SerializedName("carTime")
    val carTime: Int? = null
)
