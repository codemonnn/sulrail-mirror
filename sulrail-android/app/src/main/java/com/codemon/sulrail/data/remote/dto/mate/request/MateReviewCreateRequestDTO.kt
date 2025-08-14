package com.codemon.sulrail.data.remote.dto.mate.request

import com.google.gson.annotations.SerializedName

data class MateReviewCreateRequestDTO(
    @SerializedName("rating")
    val rating: Int, // 1~3 별점

    @SerializedName("comment")
    val comment: String? = null // 리뷰 코멘트 (선택)
)