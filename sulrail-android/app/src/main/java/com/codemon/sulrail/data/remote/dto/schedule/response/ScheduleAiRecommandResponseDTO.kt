package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.RecommandDTO
import com.google.gson.annotations.SerializedName

data class ScheduleAiRecommandResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("recommand")
    val recommand: List<RecommandDTO>,

    @SerializedName("planId")
    val planId: Long,

    @SerializedName("places")
    val places: List<PlanDTO>,

    @SerializedName("placeId")
    val placeId: Long,

    @SerializedName("secondCategoryId")
    val secondCategoryId: Long,

    @SerializedName("secondCategoryName")
    val secondCategoryName: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("address")
    val address: String? = null,
)
