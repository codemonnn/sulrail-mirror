package com.codemon.sulrail.data.remote.dto.schedule.response

import com.google.gson.annotations.SerializedName

data class ScheduleAiRecreateResponseDTO(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("aiCreationId")
    val aiCreationId: String
)
