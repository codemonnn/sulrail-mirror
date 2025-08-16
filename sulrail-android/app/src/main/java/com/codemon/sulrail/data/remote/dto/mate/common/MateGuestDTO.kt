package com.codemon.sulrail.data.remote.dto.mate.common

import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.google.gson.annotations.SerializedName

data class MateGuestDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("plans")
    val plans: List<PlanDTO>,
)
