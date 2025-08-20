package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName

data class RecommandDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("planId")
    val planId: Long,

    @SerializedName("places")
    val places: List<PlaceDTO>,
)
