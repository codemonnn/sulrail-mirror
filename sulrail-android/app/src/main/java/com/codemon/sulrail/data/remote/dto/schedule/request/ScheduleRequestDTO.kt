package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime

data class ScheduleRequestDTO(
    @SerializedName("start")
    val start: LocalDate? = null,

    @SerializedName("end")
    val end: LocalDate? = null,

    @SerializedName("sortKey")
    val sortKey: String? = null,

    @SerializedName("lastCreatedAt")
    val lastCreatedAt: LocalDateTime? = null,

    @SerializedName("lastEndDate")
    val lastEndDate: LocalDate? = null,

    @SerializedName("size")
    val size: Int? = null
)