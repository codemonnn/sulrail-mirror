package com.codemon.sulrail.presentation.ui.screen.train

import com.codemon.sulrail.domain.entity.train.TrainRecommendation

data class TrainRecommendationResultUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val scheduleId: Long,
    val planId: Long,
    val trainRecommendations: List<TrainRecommendation> = emptyList(),
    val selectedTrainRecommendation: TrainRecommendation? = null,
    val isCreatingPlan: Boolean = false
)