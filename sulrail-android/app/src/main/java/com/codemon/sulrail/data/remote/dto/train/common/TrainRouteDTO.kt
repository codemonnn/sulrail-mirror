package com.codemon.sulrail.data.remote.dto.train.common

import com.google.gson.annotations.SerializedName

data class TrainRouteDTO(

    @SerializedName("trainNo")
    val trainNo: Int,

    @SerializedName("depPlaceName")
    val depPlaceName: String,

    @SerializedName("arrPlaceName")
    val arrPlaceName: String,

    @SerializedName("depPlanTime")
    val depPlanTime: String,

    @SerializedName("arrPlanTime")
    val arrPlanTime: String,

    @SerializedName("trainGradeName")
    val trainGradeName: String,

    @SerializedName("adultCharge")
    val adultCharge: Int
)