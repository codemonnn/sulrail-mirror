package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.schedule.common.ScheduleDTO
import com.google.gson.annotations.SerializedName

data class ScheduleGuestGetResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("schedules")
    val schedules: List<ScheduleDTO>
)
