package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
import com.codemon.sulrail.domain.usecase.mate.CreateBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.DeleteBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.GetMateRecruitmentListUseCase
import com.codemon.sulrail.presentation.ui.model.mate.MateSummaryData
import com.codemon.sulrail.presentation.ui.model.mate.MateFilterState
import com.codemon.sulrail.presentation.ui.model.mate.MateMainUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateViewModel @Inject constructor(
    private val getMateRecruitmentListUseCase: GetMateRecruitmentListUseCase,
    private val createBookmarkUseCase: CreateBookmarkUseCase,
    private val deleteBookmarkUseCase: DeleteBookmarkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateMainUiState())
    val uiState: StateFlow<MateMainUiState> = _uiState


    private fun initTestData() {
        val mates = listOf(
            MateSummaryData(
                recruitmentId = "1",
                title = "서울 - 대전 - 대구 - 부산 찍고 광안리 파티",
                period = "2025.07.28 ~ 2025.07.31",
                gender = "남성",
                isLiked = false,
                imageRes = R.drawable.logo
            ),
            MateSummaryData(
                recruitmentId = "2",
                title = "강릉눈싸움 대작전",
                period = "2025.12.31 ~ 2026.01.05",
                gender = "여성",
                isLiked = true,
                imageRes = R.drawable.logo
            ),
            MateSummaryData(
                recruitmentId = "3",
                title = "대충 아무 관광지나 고고",
                period = "",
                gender = "남성",
                isLiked = false,
                imageRes = R.drawable.logo
            ),
            MateSummaryData(
                recruitmentId = "4",
                title = "제주도 한라산 등반 동행 구합니다",
                period = "2025.09.15 ~ 2025.09.17",
                gender = "여성",
                isLiked = true,
                imageRes = R.drawable.logo
            ),
            MateSummaryData(
                recruitmentId = "5",
                title = "경주 역사 탐방 투어",
                period = "2025.10.01 ~ 2025.10.03",
                gender = "남성",
                isLiked = false,
                imageRes = R.drawable.logo
            )
        )

        _uiState.update {
            it.copy(
                isLoading = false,
                searchText = "",
                mates = mates,
                errorMessage = null,
                isFilterDrawerOpen = false,
                filterState = MateFilterState()
            )
        }
    }

    init {
        // 초기 데이터 로드
//        searchMates()
        initTestData()
    }

    // 검색어 업데이트
    fun updateSearchText(newText: String) {
        _uiState.update { it.copy(searchText = newText) }
    }

    // 필터 적용 시 필터 상태 업데이트 (예시)
    fun updateFilter(newFilter: MateFilterState) {
        _uiState.update { it.copy(filterState = newFilter) }
    }

    // 에러 메시지 초기화
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // 동행목록 조회
    fun searchMates() {
        val currentSearchText = uiState.value.searchText
        val currentFilter = uiState.value.filterState

        val filterEntity = MateRecruitmentSearchFilter(
            // TODO: MVP 이후 실제 필터링 로직 구현
            start = null,
            end = null,
            regionCodes = null,
            gender = null,
            minAge = null,
            maxAge = null,
            minBudget = null,
            maxBudget = null,
            styles = null,
            isBookmark = false,
            lastCreatedAt = null,
            lastDeadline = null,
            lastLeftSeat = null
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = getMateRecruitmentListUseCase.invoke(filterEntity)

            result.fold(
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            mates = list.map { mateSummary -> mateSummary.toUiModel() }
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unknown error occurred"
                        )
                    }
                }
            )
        }
    }

    private fun updateMateIsLiked(mateId: String, isLiked: Boolean) {
        _uiState.update { currentState ->
            val updatedList = currentState.mates.map { mate ->
                if (mate.recruitmentId == mateId) mate.copy(isLiked = isLiked) else mate
            }
            currentState.copy(mates = updatedList)
        }
    }

    // 좋아요 토글
    fun toggleLike(mateId: String) {
        _uiState.update { currentState ->
            val updatedList = currentState.mates.map { mate ->
                if (mate.recruitmentId == mateId) mate.copy(isLiked = !mate.isLiked) else mate
            }
            currentState.copy(mates = updatedList)
        }
        
        // TODO: API 완성 후 주석 해제
//        viewModelScope.launch {
//            val currentMate = _uiState.value.mates.find { it.recruitmentId == mateId }
//            if (currentMate != null) {
//                val recruitmentId = mateId.toLongOrNull() ?: return@launch
//
//                if (currentMate.isLiked) {
//                    // 좋아요 취소
//                    deleteBookmarkUseCase(recruitmentId).fold(
//                        onSuccess = {
//                            updateMateIsLiked(mateId, false)
//                        },
//                        onFailure = {
//                            // 에러 처리
//                        }
//                    )
//                } else {
//                    // 좋아요 추가
//                    createBookmarkUseCase(recruitmentId).fold(
//                        onSuccess = {
//                            updateMateIsLiked(mateId, true)
//                        },
//                        onFailure = {
//                            // 에러 처리
//                        }
//                    )
//                }
//            }
//        }
    }
}

// Domain Entity → UI 모델 변환 확장 함수
private fun MateRecruitmentSummary.toUiModel(): MateSummaryData =
    MateSummaryData(
        recruitmentId = mateRecruitmentId.toString(),
        title = title,
        period = "$startDate ~ $endDate",
        gender = when (genderFilter) {
            GenderFilter.MALE -> "남성"
            GenderFilter.FEMALE -> "여성"
            GenderFilter.ALL -> "성별무관"
        },
        isLiked = bookmark,
        imageRes = R.drawable.logo
    )
