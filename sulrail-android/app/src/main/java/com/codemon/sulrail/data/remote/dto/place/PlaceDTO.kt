package com.codemon.sulrail.data.remote.dto.place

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

    @SerializedName("id")
    val latitude: Double?,

    @SerializedName("id")
    val longitude: Double?,

    @SerializedName("id")
    val firstCategory: String,

    @SerializedName("id")
    val secondCategory: String
)