package com.codemon.sulrail.data.remote.dto.train.common

import com.google.gson.annotations.SerializedName

data class RecommendDTO(

    @SerializedName("depStation")
    val depStation: DepStationDTO,

    @SerializedName("arrStation")
    val arrStation: ArrStationDTO,

    @SerializedName("train")
    val train: TrainDTO
)