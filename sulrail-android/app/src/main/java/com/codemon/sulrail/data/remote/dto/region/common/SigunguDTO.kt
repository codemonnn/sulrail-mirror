package com.codemon.sulrail.data.remote.dto.region.common

import com.google.gson.annotations.SerializedName

data class SigunguDTO(

    @SerializedName("sggCode")
    val sggCode: String,

    @SerializedName("sggName")
    val sggName: String
)