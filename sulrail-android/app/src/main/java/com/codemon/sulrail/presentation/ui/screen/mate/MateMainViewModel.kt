package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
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
    private val getMateRecruitmentListUseCase: GetMateRecruitmentListUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateMainUiState())
    val uiState: StateFlow<MateMainUiState> = _uiState

    init {
        // 초기 데이터 로드
        searchMates()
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

        val filterEntity = MateRecruitmentFilter(
            // TODO: 실제 필터링 로직 구현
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

    // 좋아요 토글 (아이디 기준, 테스트용 더미 구현)
    // TODO-jh: API 완성되면 적용
    fun toggleLike(mateId: String) {
        _uiState.update { currentState ->
            val updatedList = currentState.mates.map { mate ->
                if (mate.recruitmentId == mateId) mate.copy(isLiked = !mate.isLiked) else mate
            }
            currentState.copy(mates = updatedList)
        }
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
