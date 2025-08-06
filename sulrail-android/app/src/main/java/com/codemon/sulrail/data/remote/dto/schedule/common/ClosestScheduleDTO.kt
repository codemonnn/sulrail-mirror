package com.codemon.sulrail.data.remote.dto.schedule.common

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime

data class ClosestScheduleDTO(
    @SerializedName("id")
    val id: Boolean,

    @SerializedName("title")
    val title: String,

    @SerializedName("startDate")
    val startDate: LocalDate,

    @SerializedName("endDate")
    val endDate: LocalDate,

    @SerializedName("aiCreated")
    val aiCreated: Boolean,

    @SerializedName("owner")
    val owner: MemberDTO,

    @SerializedName("sdNames")
    val sdNames: List<String>,

    @SerializedName("plan")
    val plan: PlanDTO? = null
)
