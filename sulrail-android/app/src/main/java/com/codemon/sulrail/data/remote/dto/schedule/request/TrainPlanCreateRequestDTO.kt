package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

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
    val departTime: LocalDateTime,

    @SerializedName("arriveTime")
    val arriveTime: LocalDateTime,
)
