package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class ScheduleAiCreateRequestDTO(
    @SerializedName("start")
    val start: LocalDate,

    @SerializedName("end")
    val end: LocalDate,

    @SerializedName("codes")
    val codes: List<String>,

    @SerializedName("personnel")
    val personnel: Int? = null,

    @SerializedName("tags")
    val tags: List<Long>? = null,
)
