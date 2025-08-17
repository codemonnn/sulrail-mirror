package com.codemon.sulrail.data.remote.dto.place.common

import com.google.gson.annotations.SerializedName

data class AIRecommendDTO(
    @SerializedName("category")
    val category: String,
    @SerializedName("places")
    val places: List<PlaceDTO>
)
