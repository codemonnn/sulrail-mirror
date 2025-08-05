package com.codemon.sulrail.data.remote.dto.schedule

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class TrainPlanDTO(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: LocalDateTime,

    @SerializedName("train")
    val train: TrainDTO,

    @SerializedName("departureSection")
    val departureSection: SectionDTO,

    @SerializedName("arrivalSection")
    val arrivalSection: SectionDTO
)