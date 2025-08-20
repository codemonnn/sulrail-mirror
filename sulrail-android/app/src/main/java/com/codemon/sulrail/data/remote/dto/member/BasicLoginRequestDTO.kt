package com.codemon.sulrail.data.remote.dto.member

import com.google.gson.annotations.SerializedName

data class BasicLoginRequestDTO(
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String
)