package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail

data class MateDetailUiState(
    val mateRecruitmentId: Long,
    val isLoading: Boolean = true,
    val mateDetail: MateRecruitmentDetail? = null,
    val errorMessage: String? = null,
    val isHost: Boolean = false,
    val isJoining: Boolean = false,
    val isJoinSuccess: Boolean = false
)