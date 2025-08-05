package com.codemon.sulrail.data.remote.dto.schedule

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class CustomPlanDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: LocalDateTime,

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