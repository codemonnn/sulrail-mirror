package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.schedule.common.CandidateDTO
import com.google.gson.annotations.SerializedName

data class PushPullGetResponsetDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("candidates")
    val candidates: List<CandidateDTO>
)
