package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary

data class MateSearchUiState(
    val isLoading: Boolean = false,
    val recruitments: List<MateRecruitmentSummary> = emptyList(),
    val errorMessage: String? = null,
    val hasNext: Boolean = false,
    val isBookmarkOnly: Boolean = false
)