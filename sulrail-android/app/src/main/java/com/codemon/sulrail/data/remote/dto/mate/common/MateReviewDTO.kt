package com.codemon.sulrail.data.remote.dto.mate.common

import com.google.gson.annotations.SerializedName

data class MateReviewDTO(
    @SerializedName("userId")
    val userId: Long,

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("comment")
    val comment: String? = null
)