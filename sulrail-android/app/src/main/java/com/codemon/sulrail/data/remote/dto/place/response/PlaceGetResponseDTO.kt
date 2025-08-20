package com.codemon.sulrail.data.remote.dto.place.response

import com.codemon.sulrail.data.remote.dto.place.common.PlaceDTO
import com.google.gson.annotations.SerializedName

data class PlaceGetResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("places")
    val places: List<PlaceDTO>
)