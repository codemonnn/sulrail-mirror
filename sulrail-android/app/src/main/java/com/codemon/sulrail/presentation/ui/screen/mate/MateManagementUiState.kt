package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary

data class MateManagementUiState(
    val selectedTab: MateManagementTab = MateManagementTab.APPLIED,
    val appliedMateRecruitmentSummarys: List<MateRecruitmentSummary> = emptyList(),
    val ongoingMateRecruitmentSummarys: List<MateRecruitmentSummary> = emptyList(),
    val pastMateRecruitmentSummarys: List<MateRecruitmentSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class MateManagementTab(val displayName: String) {
    APPLIED("신청 중"),
    ONGOING("동행 중"),
    PAST("지난 동행")
}