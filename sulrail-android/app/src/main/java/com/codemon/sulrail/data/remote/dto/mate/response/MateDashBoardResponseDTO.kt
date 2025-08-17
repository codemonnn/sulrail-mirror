package com.codemon.sulrail.data.remote.dto.mate.response

import com.codemon.sulrail.data.remote.dto.mate.common.MateRecruitmentDTO
import com.google.gson.annotations.SerializedName

data class MateDashBoardResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("totalGuestCount")
    val totalGuestCount: Int,

    @SerializedName("totalHostCount")
    val totalHostCount: Int,

    @SerializedName("applyChatCount")
    val applyChatCount: Int = 0,

    @SerializedName("closestDeadlineMates")
    val closestDeadlineMates: List<MateRecruitmentDTO>,

    @SerializedName("closestPostedMates")
    val closestPostedMates: List<MateRecruitmentDTO>
)