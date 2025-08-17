package com.codemon.sulrail.data.remote.dto.place.response

import com.codemon.sulrail.data.remote.dto.place.common.PlaceCategoryDTO
import com.codemon.sulrail.data.remote.dto.place.common.PlaceDetailDTO
import com.codemon.sulrail.data.remote.dto.place.common.PlaceMenuDTO
import com.codemon.sulrail.data.remote.dto.place.common.RegionDTO
import com.google.gson.annotations.SerializedName

data class PlaceDetailGetResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("region")
    val region: RegionDTO,

    @SerializedName("placeCategory")
    val placeCategory: PlaceCategoryDTO,

    @SerializedName("place")
    val place: PlaceDetailDTO,

    @SerializedName("menus")
    val menus: List<PlaceMenuDTO>?
)