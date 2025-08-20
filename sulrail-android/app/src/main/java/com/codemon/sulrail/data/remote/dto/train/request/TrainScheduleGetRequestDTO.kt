package com.codemon.sulrail.data.remote.dto.train.request

import com.google.gson.annotations.SerializedName

data class TrainScheduleGetRequestDTO(

    @SerializedName("depPlaceCode")
    val depPlaceCode: String,

    @SerializedName("arrPlaceCode")
    val arrPlaceCode: String,

    @SerializedName("depDate")
    val depDate: String,

    @SerializedName("size")
    val size: Int?,

    @SerializedName("lastDepPlanTime")
    val lastDepPlanTime: String?,

    @SerializedName("lastTrainNo")
    val lastTrainNo: Int?
)