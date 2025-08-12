package com.codemon.sulrail.data.remote.dto.place.common

import com.google.gson.annotations.SerializedName

data class PlaceCategoryDTO(

    @SerializedName("placeFirstCategoryId")
    val placeCategoryId: Long,

    @SerializedName("placeFirstCategoryName")
    val name: String
)