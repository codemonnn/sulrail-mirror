package com.codemon.sulrail.data.remote.dto.place.response

import com.codemon.sulrail.data.remote.dto.place.common.PlaceCategoryDTO
import com.google.gson.annotations.SerializedName

data class PlaceCategoryGetResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("categories")
    val categories: List<PlaceCategoryDTO>
)