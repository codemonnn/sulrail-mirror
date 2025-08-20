package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName

data class StationDTO(
    @SerializedName("id")
    val stationId: Long?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("latitude")
    val latitude: Double?,

    @SerializedName("longitude")
    val longitude: Double?
)