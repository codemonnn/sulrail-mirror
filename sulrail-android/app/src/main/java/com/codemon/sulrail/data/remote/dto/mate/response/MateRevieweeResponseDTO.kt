package com.codemon.sulrail.data.remote.dto.mate.response

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.google.gson.annotations.SerializedName

data class MateRevieweeResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("reviewees")
    val reviewees: List<MemberDTO>
)