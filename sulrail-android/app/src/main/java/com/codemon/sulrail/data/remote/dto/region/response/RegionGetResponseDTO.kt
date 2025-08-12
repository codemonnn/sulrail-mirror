package com.codemon.sulrail.data.remote.dto.region.response

import com.codemon.sulrail.data.remote.dto.region.common.SidoDTO
import com.google.gson.annotations.SerializedName

data class RegionGetResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("sds")
    val sds: List<SidoDTO>
)