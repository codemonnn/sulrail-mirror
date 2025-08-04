package com.codemon.sulrail.data.remote.dto.schedule

import com.google.gson.annotations.SerializedName

data class ScheduleResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("hasNext")
    val hasNext: Boolean,

    @SerializedName("schedules")
    val schedules: List<ScheduleDTO>
)