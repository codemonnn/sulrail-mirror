package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class MateScheduleCreateRequestDTO(

    @SerializedName("mateRecruitmentId")
    val mateRecruitmentId: Long
)
