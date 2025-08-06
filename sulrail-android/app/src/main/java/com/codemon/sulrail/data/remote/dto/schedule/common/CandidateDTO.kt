package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName

data class CandidateDTO(
    @SerializedName("id")
    val id: String,

    @SerializedName("plans")
    val plans: List<PlanDTO>
)
