package com.codemon.sulrail.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CommonResponse (
    @SerializedName("success")
    val success: Boolean = false // API 성공 여부
)