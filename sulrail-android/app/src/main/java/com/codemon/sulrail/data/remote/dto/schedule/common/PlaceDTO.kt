package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName
import java.time.LocalTime

data class PlaceDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("firstCategory")
    val firstCategory: String,

    @SerializedName("secondCategory")
    val secondCategory: String,

    @SerializedName("streetAddress")
    val streetAddress: String? = null,

    @SerializedName("lotAddress")
    val lotAddress: String? = null,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double
)