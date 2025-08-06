package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class PlanSequenceUpdateRequestDTO(
    @SerializedName("planId")
    val planId: Long,

    @SerializedName("anchorPlanId")
    val anchorPlanId: Long,

    @SerializedName("direction")
    val direction: String,
)
