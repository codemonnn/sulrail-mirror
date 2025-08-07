package com.codemon.sulrail.data.remote.dto.train.response

import com.codemon.sulrail.data.remote.dto.train.common.TrainRouteDTO
import com.google.gson.annotations.SerializedName

data class TrainScheduleGetResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("route")
    val route: List<TrainRouteDTO>,

    @SerializedName("totalCount")
    val totalCount: Int,

    @SerializedName("pageNo")
    val pageNo: Int,

    @SerializedName("numOfRows")
    val numOfRows: Int
)