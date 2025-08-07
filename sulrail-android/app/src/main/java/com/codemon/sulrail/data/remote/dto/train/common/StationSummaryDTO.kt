package com.codemon.sulrail.data.remote.dto.train.common

import com.google.gson.annotations.SerializedName

data class StationSummaryDTO(
    @SerializedName("stationCode")
    val stationCode: String,

    @SerializedName("stationName")
    val stationName: String
)