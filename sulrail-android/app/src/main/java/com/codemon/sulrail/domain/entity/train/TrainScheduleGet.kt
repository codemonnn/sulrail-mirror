package com.codemon.sulrail.domain.entity.train

import java.time.LocalDate

data class TrainScheduleGet(

    val depPlaceCode: String,
    val arrPlaceCode: String,
    val depDate: LocalDate,
    val size: Int?,
    val lastDepPlanTime: String?,
    val lastTrainNo: Int?
)