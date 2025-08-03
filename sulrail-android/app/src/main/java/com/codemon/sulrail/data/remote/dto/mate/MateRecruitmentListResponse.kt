package com.codemon.sulrail.data.remote.dto.mate

import com.google.gson.annotations.SerializedName

data class MateRecruitmentListResponse(
    @SerializedName("success")
    val success: Boolean, // API 성공 여부

    @SerializedName("recruitments")
    val recruitments: List<MateRecruitment> // 동행 구인 글 목록
)