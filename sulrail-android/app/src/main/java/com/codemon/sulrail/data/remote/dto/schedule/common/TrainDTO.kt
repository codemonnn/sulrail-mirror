package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName

data class TrainDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("number")
    val number: String
)