package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.schedule.common.ScheduleDTO
import com.google.gson.annotations.SerializedName

data class ScheduleDetailResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("schedule")
    val schedule: ScheduleDTO
)