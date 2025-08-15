package com.codemon.sulrail.data.remote.dto.schedule.response

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.google.gson.annotations.SerializedName

data class ScheduleAiCreateResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("aiCreationId")
    val aiCreationId: String

)
