package com.codemon.sulrail.domain.entity.train

data class TrainSchedule(
    val trainNo: Int,
    val depPlaceName: String,
    val arrPlaceName: String,
    val depPlanTime: String,
    val arrPlanTime: String,
    val trainGradeName: String,
    val adultCharge: Int
)