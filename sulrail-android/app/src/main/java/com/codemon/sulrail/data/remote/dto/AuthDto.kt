package com.codemon.sulrail.data.remote.dto

import com.google.gson.annotations.SerializedName

// 일반 로그인 요청
data class BasicLoginRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String
)

// OAuth 로그인 요청
data class OAuthLoginRequest(
    @SerializedName("type")
    val type: String // "kakao" or "google"
)

// 공통 응답
data class ApiResponse(
    @SerializedName("success")
    val success: Boolean
)

// 일반 로그인 응답
data class BasicLoginResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("userId")
    val userId: Int
)

// 토큰 정보
data class TokenInfo(
    val accessToken: String,
    val refreshToken: String
)