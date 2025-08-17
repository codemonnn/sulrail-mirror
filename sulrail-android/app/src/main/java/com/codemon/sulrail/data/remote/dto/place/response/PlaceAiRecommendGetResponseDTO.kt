package com.codemon.sulrail.data.remote.dto.place.response

import com.codemon.sulrail.data.remote.dto.place.common.AIRecommendDTO
import com.google.gson.annotations.SerializedName

data class PlaceAiRecommendGetResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("recommends")
    val recommends: List<AIRecommendDTO>
)
