package com.codemon.sulrail.data.remote.dto.schedule.request

import com.google.gson.annotations.SerializedName

data class PushPullCreateRequestDTO(
    @SerializedName("candidateId")
    val candidateId: String,
)