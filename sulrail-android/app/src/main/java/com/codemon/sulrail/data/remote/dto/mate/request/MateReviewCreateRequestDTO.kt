package com.codemon.sulrail.data.remote.dto.mate.request

import com.codemon.sulrail.data.remote.dto.mate.common.MateReviewDTO
import com.google.gson.annotations.SerializedName

data class MateReviewCreateRequestDTO(

    @SerializedName("mateRecruitmentId")
    val mateRecruitmentId: Long,

    @SerializedName("mateReview")
    val mateReview: List<MateReviewDTO>
)