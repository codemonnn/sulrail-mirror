package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitment

data class MateSearchUiState(
    val isLoading: Boolean = false,
    val recruitments: List<MateRecruitment> = emptyList(),
    val errorMessage: String? = null,
    val hasNext: Boolean = false,
    val isBookmarkOnly: Boolean = false
)