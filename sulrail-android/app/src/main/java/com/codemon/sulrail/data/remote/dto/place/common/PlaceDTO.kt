package com.codemon.sulrail.data.remote.dto.place.common

import com.google.gson.annotations.SerializedName

data class PlaceDTO(

    @SerializedName("id")
    val placeId: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("image")
    val image: String?,

    @SerializedName("streetAddress")
    val streetAddress: String?,

    @SerializedName("lotAddress")
    val lotAddress: String?,

    @SerializedName("latitude")
    val latitude: Double?,

    @SerializedName("longitude")
    val longitude: Double?,

    @SerializedName("firstCategoryName")
    val firstCategory: String,

    @SerializedName("SecondCategoryName")
    val secondCategory: String,

    @SerializedName("relevanceScore")
    val relevanceScore: Double
)