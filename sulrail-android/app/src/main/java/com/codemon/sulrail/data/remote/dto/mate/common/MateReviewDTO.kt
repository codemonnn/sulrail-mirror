package com.codemon.sulrail.data.remote.dto.mate.common

import com.google.gson.annotations.SerializedName

data class MateReviewDTO(
    @SerializedName("content")
    val content: String,

    @SerializedName("rating")
    val rating: Short
)
