package com.codemon.sulrail.data.remote.dto.place

import com.google.gson.annotations.SerializedName

data class PlaceCategoryDTO(

    @SerializedName("id")
    val placeCategoryId: Long,

    @SerializedName("name")
    val name: String
)