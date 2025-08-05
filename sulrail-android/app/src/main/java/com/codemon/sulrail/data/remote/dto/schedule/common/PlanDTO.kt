package com.codemon.sulrail.data.remote.dto.schedule.common

import com.google.gson.annotations.SerializedName

data class PlanDTO(
    @SerializedName("planType")
    val planType: String,

    @SerializedName("distance")
    val distance: Double,

    @SerializedName("placePlan")
    val placePlan: PlacePlanDTO? = null,

    @SerializedName("trainPlan")
    val trainPlan: TrainPlanDTO? = null,

    @SerializedName("customPlan")
    val customPlan: CustomPlanDTO? = null
)