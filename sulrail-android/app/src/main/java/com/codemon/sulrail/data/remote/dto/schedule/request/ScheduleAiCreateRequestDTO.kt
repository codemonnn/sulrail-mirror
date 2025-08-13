package com.codemon.sulrail.data.remote.dto.schedule.request

import com.codemon.sulrail.domain.model.CompanionType
import com.codemon.sulrail.domain.model.ScheduleStyle
import com.codemon.sulrail.domain.model.TravelTheme
import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class ScheduleAiCreateRequestDTO(
    @SerializedName("title")
    val title: String,

    @SerializedName("start")
    val start: String,

    @SerializedName("end")
    val end: String,

    @SerializedName("codes")
    val codes: List<String>,

    @SerializedName("travelTheme")
    val travelTheme: TravelTheme,

    @SerializedName("companionType")
    val companionType: CompanionType,

    @SerializedName("scheduleStyle")
    val scheduleStyle: ScheduleStyle
)
