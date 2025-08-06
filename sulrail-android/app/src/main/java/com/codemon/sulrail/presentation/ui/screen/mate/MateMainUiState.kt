package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary

data class MateMainUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val recruitments: List<MateRecruitmentSummary> = emptyList(),
    val hasNext: Boolean = false
)