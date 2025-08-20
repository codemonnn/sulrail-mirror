package com.codemon.sulrail.data.remote.dto.train.response

import com.codemon.sulrail.data.remote.dto.train.common.StationSummaryDTO
import com.google.gson.annotations.SerializedName

data class TrainGetResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("stations")
    val stations: List<StationSummaryDTO>
)