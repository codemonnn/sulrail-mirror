package com.codemon.sulrail.domain.entity.train

data class TrainRecommendation(
    val trainNo: Int,
    val depStationId: Long,
    val arrStationId: Long,
    val depPlaceName: String,
    val arrPlaceName: String,
    val depPlanTime: String,
    val arrPlanTime: String,
    val trainGradeName: String,
    val recommendationReason: String,
)