package com.codemon.sulrail.data.remote.dto.place.response

import com.codemon.sulrail.data.remote.dto.place.PlaceCategoryDTO
import com.codemon.sulrail.data.remote.dto.place.PlaceDetailDTO
import com.codemon.sulrail.data.remote.dto.place.RegionDTO
import com.google.gson.annotations.SerializedName

data class PlaceDetailGetResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("region")
    val region: RegionDTO,

    @SerializedName("placeCategory")
    val placeCategory: PlaceCategoryDTO,

    @SerializedName("place")
    val place: PlaceDetailDTO
)