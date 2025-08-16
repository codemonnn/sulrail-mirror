package com.codemon.sulrail.data.remote.dto.member

import com.codemon.sulrail.data.remote.dto.mate.common.MateReviewDTO
import com.google.gson.annotations.SerializedName

data class MemberInfoResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("username")
    val username: String,

    @SerializedName("phone")
    val phone: String,

    @SerializedName("profile")
    val profile: String,

    @SerializedName("nickname")
    val nickname: String,

    @SerializedName("gender")
    val gender: String,

    @SerializedName("birthDate")
    val birthDate: String,

    @SerializedName("intoduction")
    val introduction: String?,

    @SerializedName("mbti")
    val mbti: String?,

    @SerializedName("sulrailSpeed")
    val sulrailSpeed: Double,

    @SerializedName("mateReviews")
    val mateReviews: List<MateReviewDTO>,
)
