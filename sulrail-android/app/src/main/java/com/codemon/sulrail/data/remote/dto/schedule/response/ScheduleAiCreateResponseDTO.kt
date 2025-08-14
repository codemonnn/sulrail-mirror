package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.google.gson.annotations.SerializedName

data class ScheduleAiCreateResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("startDate")
    val startDate: String,

    @SerializedName("endDate")
    val endDate: String,

    @SerializedName("aiCreated")
    val aiCreated: Boolean,

    @SerializedName("owner")
    val owner: MemberDTO,

    @SerializedName("regions")
    val regions: List<RegionDTO>,

    @SerializedName("plans")
    val plans: List<PlanDTO>

)
