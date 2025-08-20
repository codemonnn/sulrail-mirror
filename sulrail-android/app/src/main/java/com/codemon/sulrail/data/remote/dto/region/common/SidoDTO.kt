package com.codemon.sulrail.data.remote.dto.region.common

import com.google.gson.annotations.SerializedName

data class SidoDTO(

    @SerializedName("sdCode")
    val sdCode: String,

    @SerializedName("sdName")
    val sdName: String,

    @SerializedName("sggs")
    val sggs: List<SigunguDTO>
)