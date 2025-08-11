package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class CustomPlanCreateRequestDTO(
    @SerializedName("scheduleId")
    val scheduleId: Long,

    @SerializedName("date")
    val date: String,

    @SerializedName("startTime")
    val startTime: String? = null,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String? = null,

    @SerializedName("address")
    val address: String? = null
)
