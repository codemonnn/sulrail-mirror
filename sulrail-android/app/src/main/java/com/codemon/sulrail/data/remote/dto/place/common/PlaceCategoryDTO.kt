package com.codemon.sulrail.data.remote.dto.place.common

import com.google.gson.annotations.SerializedName

data class PlaceCategoryDTO(

    @SerializedName("id")
    val placeFirstCategoryId: Long,

    @SerializedName("name")
    val placeFirstCategoryName: String
)