package com.codemon.sulrail.data.remote.dto.schedule.response

import com.google.gson.annotations.SerializedName

data class ScheduleAiConfirmedResponseDTO(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("scheduleId")
    val scheduleId: Long
)