package com.codemon.sulrail.data.remote.dto.schedule.response

import com.google.gson.annotations.SerializedName

data class PlacePlanCreateResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("planId")
    val planId: Long
)
