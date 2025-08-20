package com.codemon.sulrail.data.remote.dto.member

import com.google.gson.annotations.SerializedName

data class UserReviewDTO(

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("content")
    val content: String
)