package com.codemon.sulrail.data.remote.dto.schedule.response

import com.google.gson.annotations.SerializedName

data class ScheduleCreateResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("scheduleId")
    val scheduleId: Long
)
