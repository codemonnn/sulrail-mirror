package com.codemon.sulrail.data.remote.dto.chat.request

import com.google.gson.annotations.SerializedName

data class ApplyMateRecruitmentRequestDTO(

    @SerializedName("mateRecruitmentId")
    val mateRecruitmentId: Long
)