package com.codemon.sulrail.data.remote.dto.mate.response

import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.google.gson.annotations.SerializedName

data class MateRecruitmentPlansResponseDTO(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("plans")
    val plans: List<PlanDTO>
)