package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class ScheduleAiConfirmedRequestDTO(
    @SerializedName("aiCreationId")
    val aiCreationId: String
)
