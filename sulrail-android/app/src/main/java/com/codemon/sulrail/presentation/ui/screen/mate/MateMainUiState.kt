package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.MateDashBoard
import com.codemon.sulrail.domain.entity.mate.MateRecruitment

data class MateMainUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val dashBoard: MateDashBoard? = null,
    val recruitments: List<MateRecruitment> = emptyList(),
    val hasNext: Boolean = false
)