package com.codemon.sulrail.data.remote.dto.place.request

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class PlaceReviewGetRequestDTO(

    @SerializedName("lastLike")
    val lastLike: Long?,

    @SerializedName("lastCreatedAt")
    val lastCreatedAt: LocalDateTime?,

    @SerializedName("sort")
    val sort: String?
)