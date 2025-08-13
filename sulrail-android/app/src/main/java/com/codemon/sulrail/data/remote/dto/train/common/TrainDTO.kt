package com.codemon.sulrail.data.remote.dto.train.common

import com.google.gson.annotations.SerializedName

data class TrainDTO(

    @SerializedName("trainNo")
    val trainNo: Int,

    @SerializedName("trainGradeName")
    val trainGradeName: String,

    @SerializedName("depPlanTime")
    val depPlanTime: String,

    @SerializedName("arrPlanTime")
    val arrPlanTime: String,

    @SerializedName("recommendationReason")
    val recommendationReason: String
)