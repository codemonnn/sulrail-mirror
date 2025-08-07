package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class TrainPlanCreateRequestDTO(
    @SerializedName("scheduleId")
    val scheduleId: Long,

    @SerializedName("trainType")
    val trainType: String,

    @SerializedName("startStationId")
    val startStationId: Long,

    @SerializedName("endStationId")
    val endStationId: Long,

    @SerializedName("departTime")
    val departTime: String,

    @SerializedName("arriveTime")
    val arriveTime: String,
)
