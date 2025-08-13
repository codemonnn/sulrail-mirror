package com.codemon.sulrail.data.remote.dto.place.common

import com.google.gson.annotations.SerializedName

data class PlaceCategoryDTO(

    @SerializedName("id")
    val placeCategoryId: Long,

    @SerializedName("name")
    val name: String
)