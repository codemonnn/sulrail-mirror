package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.schedule.common.ClosestScheduleDTO
import com.google.gson.annotations.SerializedName

data class ScheduleClosestResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("schedule")
    val schedule: ClosestScheduleDTO? = null
)
