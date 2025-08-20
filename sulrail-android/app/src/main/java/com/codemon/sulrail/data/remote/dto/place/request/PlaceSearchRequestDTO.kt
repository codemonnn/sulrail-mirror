package com.codemon.sulrail.data.remote.dto.place.request

import com.google.gson.annotations.SerializedName

data class PlaceSearchRequestDTO(

    @SerializedName("keyword")
    val keyword: String,

    @SerializedName("firstCategoryId")
    val firstCategoryId: Long?,

    @SerializedName("regionCode")
    val regionCode: String?,

    @SerializedName("pageSize")
    val pageSize: Int?,

    @SerializedName("lastRelevanceScore")
    val lastRelevanceScore: Double?,

    @SerializedName("lastPlaceId")
    val lastPlaceId: Long?
)