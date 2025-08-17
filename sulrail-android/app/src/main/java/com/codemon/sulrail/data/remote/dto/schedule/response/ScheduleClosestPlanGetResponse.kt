package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.google.gson.annotations.SerializedName

data class ScheduleClosestPlanGetResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("plan")
    val plan: PlanDTO
)
