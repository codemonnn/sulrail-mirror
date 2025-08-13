package com.codemon.sulrail.data.remote.dto.train.response

import com.codemon.sulrail.data.remote.dto.train.common.RecommendDTO
import com.google.gson.annotations.SerializedName

data class TrainRecommendResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("planId")
    val planId: Long,

    @SerializedName("recommends")
    val recommends: List<RecommendDTO>
)