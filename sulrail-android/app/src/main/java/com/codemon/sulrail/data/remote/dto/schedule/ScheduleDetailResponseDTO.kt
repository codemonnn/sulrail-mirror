package com.codemon.sulrail.data.remote.dto.schedule

import com.google.gson.annotations.SerializedName

data class ScheduleDetailResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("schedule")
    val schedule: ScheduleDTO
)