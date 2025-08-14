package com.codemon.sulrail.data.remote.dto.mate.response

import com.codemon.sulrail.data.remote.dto.mate.common.MateRecruitmentDTO
import com.google.gson.annotations.SerializedName

data class MateRecruitmentListResponseDTO(
    @SerializedName("success")
    val success: Boolean, // API 성공 여부

    @SerializedName("hasNext")
    val hasNext: Boolean,

    @SerializedName("mateRecruitments")
    val recruitments: List<MateRecruitmentDTO> // 동행 구인 글 목록
)