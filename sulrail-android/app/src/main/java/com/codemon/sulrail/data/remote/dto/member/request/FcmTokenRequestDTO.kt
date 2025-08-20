package com.codemon.sulrail.data.remote.dto.member.request

import com.google.gson.annotations.SerializedName

data class FcmTokenRequestDTO(

    @SerializedName("token")
    val token: String,
)
