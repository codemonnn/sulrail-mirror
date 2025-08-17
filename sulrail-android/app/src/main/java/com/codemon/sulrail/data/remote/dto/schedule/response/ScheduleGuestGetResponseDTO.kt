package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.mate.common.MateGuestDTO
import com.google.gson.annotations.SerializedName

data class ScheduleGuestGetResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("mates")
    val mates: List<MateGuestDTO>
)
