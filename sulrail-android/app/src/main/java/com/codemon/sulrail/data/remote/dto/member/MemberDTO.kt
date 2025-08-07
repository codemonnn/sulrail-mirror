package com.codemon.sulrail.data.remote.dto.member

import com.google.gson.annotations.SerializedName

data class MemberDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("nickname")
    val nickname: String,

    @SerializedName("profile")
    val profile: String?
)