package com.codemon.sulrail.data.remote.dto.place.request

import com.google.gson.annotations.SerializedName

data class PlaceSearchRequestDTO(

    @SerializedName("keyword")
    val keyword: String,

    @SerializedName("firstCategoryId")
    val firstCategoryId: Long?,

    @SerializedName("code")
    val code: String?,

    @SerializedName("size")
    val size: Short?,

    @SerializedName("lastPlaceId")
    val lastPlaceId: Long?
)