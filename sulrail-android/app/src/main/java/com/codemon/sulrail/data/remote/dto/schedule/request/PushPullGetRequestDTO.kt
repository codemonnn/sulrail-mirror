package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class PushPullGetRequestDTO(
    @SerializedName("schedule-id")
    val scheduleId: Long,

    @SerializedName("plan-id")
    val planId: Long,

    @SerializedName("hour")
    val hour: Int,

    @SerializedName("type")
    val type: String
)
