package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName

data class PlacePlanDTO(
    @SerializedName("id")
    val id: Long?,

    @SerializedName("date")
    val date: String?,

    @SerializedName("startTime")
    val startTime: String? = null,

    @SerializedName("place")
    val place: PlaceDTO?
)