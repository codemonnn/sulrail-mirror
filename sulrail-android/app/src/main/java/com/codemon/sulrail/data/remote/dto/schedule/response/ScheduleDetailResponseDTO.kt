package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.ScheduleDTO
import com.google.gson.annotations.SerializedName

data class RegionDTO(
    @SerializedName("code")
    val code: String,
    
    @SerializedName("name")
    val name: String
)

data class ScheduleDetailResponseDTO(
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