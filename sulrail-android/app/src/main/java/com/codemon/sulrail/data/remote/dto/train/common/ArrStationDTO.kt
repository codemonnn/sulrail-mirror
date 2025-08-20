package com.codemon.sulrail.data.remote.dto.train.common

import com.google.gson.annotations.SerializedName

data class ArrStationDTO(

    @SerializedName("stationId")
    val stationId: Long,

    @SerializedName("arrPlaceName")
    val arrPlaceName: String,

    @SerializedName("stationCode")
    val stationCode: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double
)