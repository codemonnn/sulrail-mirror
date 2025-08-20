package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class ScheduleGuestGetRequestDTO(
    @SerializedName("date")
    val date: LocalDate,
)
