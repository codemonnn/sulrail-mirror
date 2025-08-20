package com.codemon.sulrail.data.remote.dto.place.common

import com.google.gson.annotations.SerializedName

data class PlaceMenuDTO(

    @SerializedName("name")
    val name: String,

    @SerializedName("price")
    val price: Int
)