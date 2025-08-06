package com.codemon.sulrail.data.remote.dto.member

import com.google.gson.annotations.SerializedName

// 일반 로그인 응답
data class BasicLoginResponseDTO(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("userId")
    val userId: Long
)

