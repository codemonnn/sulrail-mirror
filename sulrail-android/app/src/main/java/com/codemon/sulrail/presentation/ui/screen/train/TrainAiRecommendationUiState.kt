package com.codemon.sulrail.presentation.ui.screen.train

import com.codemon.sulrail.domain.entity.schedule.plan.Plan

data class TrainAiRecommendationUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val scheduleId: Long,
    val plans: List<Plan> = emptyList(),
    val selectedPlanId: Long? = null
)