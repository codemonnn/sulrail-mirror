package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class CustomPlanDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: LocalDate,

    @SerializedName("startTime")
    val startTime: LocalTime? = null,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double
)