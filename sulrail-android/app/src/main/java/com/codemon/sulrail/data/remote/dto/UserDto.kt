package com.codemon.sulrail.data.remote.dto

import java.io.File

data class UsernameCheckResponse(
    val success: Boolean,
    val isUnique: Boolean
)

data class NicknameCheckResponse(
    val success: Boolean,
    val isUnique: Boolean
)

data class SignUpRequest(
    val username: String,
    val password: String,
    val nickname: String,
    val name: String,
    val phone: String,
    val gender: String,
    val birthDate: String,
    val introduction: String?,
    val mbti: String?,
    val profile: File?,
    val key: String
)

data class SendCodeRequest(
    val phone: String
)

data class SendCodeResponse(
    val success: Boolean,
    val isSent: Boolean
)

data class VerifyCodeRequest(
    val phone: String,
    val code: String,
    val username: String,
    val password: String
)

data class VerifyCodeResponse(
    val success: Boolean
)
