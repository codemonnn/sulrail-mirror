package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class ScheduleAiRecommandRequestDTO(
    @SerializedName("plans")
    val plans: List<Long>,

    @SerializedName("categories")
    val categories: List<Long>? = null
)
