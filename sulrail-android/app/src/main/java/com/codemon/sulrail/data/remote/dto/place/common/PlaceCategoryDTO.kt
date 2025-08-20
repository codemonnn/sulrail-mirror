package com.codemon.sulrail.data.remote.dto.place.common

import com.google.gson.annotations.SerializedName

data class PlaceCategoryDTO(

    @SerializedName("placeFirstCategoryId")
    val placeFirstCategoryId: Long,

    @SerializedName("placeFirstCategoryName")
    val placeFirstCategoryName: String,

    @SerializedName("placeSecondCategoryId")
    val placeSecondCategoryId: Long,

    @SerializedName("placeSecondCategoryName")
    val placeSecondCategoryName: String
)