package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class MateManagementViewModel @Inject constructor(
    // TODO: UseCase 연동
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateManagementUiState())
    val uiState: StateFlow<MateManagementUiState> = _uiState.asStateFlow()

    init {
//        loadMateData()
        initTestData()
    }

    private fun initTestData() {
        val appliedSchedules = listOf(
            MateRecruitmentSummary(
                mateRecruitmentId = 1L,
                title = "서울 - 부산 KTX 당일치기",
                startDate = LocalDateTime.of(2025, 8, 15, 0, 0, 0),
                endDate = LocalDateTime.of(2025, 8, 15, 23, 59, 59),
                genderFilter = GenderFilter.ANY,
                isClosed = false,
                bookmark = false,
                sdNames = listOf("서울", "대전", "부산")
            ),
            MateRecruitmentSummary(
                mateRecruitmentId = 2L,
                title = "전국 일주 기차 여행",
                startDate = LocalDateTime.of(2025, 9, 1, 0, 0),
                endDate = LocalDateTime.of(2025, 9, 7, 23, 59, 59),
                genderFilter = GenderFilter.MALE,
                isClosed = false,
                bookmark = false,
                sdNames = listOf("서울", "대전", "대구", "부산")
            )
        )

        val ongoingSchedules = listOf(
            MateRecruitmentSummary(
                mateRecruitmentId = 3L,
                title = "남부 지방 맛집 투어",
                startDate = LocalDateTime.of(2025, 8, 1, 0, 0, 0),
                endDate = LocalDateTime.of(2025, 8, 10, 23, 59, 59),
                genderFilter = GenderFilter.MALE,
                isClosed = false,
                bookmark = false,
                sdNames = listOf("서울", "여수", "익산", "전주")
            )
        )

        val pastSchedules = listOf(
            MateRecruitmentSummary(
                mateRecruitmentId = 4L,
                title = "강릉 바다 여행",
                startDate = LocalDateTime.of(2025, 7, 1, 0, 0, 0),
                endDate = LocalDateTime.of(2025, 7, 3, 23, 59, 59),
                genderFilter = GenderFilter.FEMALE,
                isClosed = false,
                bookmark = false,
                sdNames = listOf("서울", "강릉", "속초", "원주")
            )
        )

        _uiState.update {
            it.copy(
                appliedMateRecruitmentSummarys = appliedSchedules,
                ongoingMateRecruitmentSummarys = ongoingSchedules,
                pastMateRecruitmentSummarys = pastSchedules,
                isLoading = false,
                error = null
            )
        }
    }

    fun selectTab(tab: MateManagementTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    private fun loadMateData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // TODO: 데이터 로딩
                // val appliedData = getMateApplicationsUseCase()
                // val ongoingData = getOngoingMatesUseCase()  
                // val pastData = getPastMatesUseCase()

                _uiState.update {
                    it.copy(
                        // appliedMateRecruitmentSummarys = appliedData,
                        // ongoingMateRecruitmentSummarys = ongoingData,
                        // pastMateRecruitmentSummarys = pastData,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message ?: "데이터를 불러오는데 실패했습니다",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun retryLoadData() {
        loadMateData()
    }
}