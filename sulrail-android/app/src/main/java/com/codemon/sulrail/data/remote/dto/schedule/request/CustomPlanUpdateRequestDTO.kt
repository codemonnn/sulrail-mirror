package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime

data class CustomPlanUpdateRequestDTO(
    @SerializedName("planId")
    val planId: Long,

    @SerializedName("date")
    val date: LocalDate,

    @SerializedName("startTime")
    val startTime: LocalDateTime? = null,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String? = null,

    @SerializedName("address")
    val address: String? = null
)
