package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate

data class MateRecruitmentCreateUiState(
    val mateRecruitment: MateRecruitmentCreate = MateRecruitmentCreate(),
    val maximumPeopleText: String = "",
    val budgetText: String = "",
    val selectedRecruitmentCount: Int? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val validationError: String? = null,
    val isCreateComplete: Boolean = false
)