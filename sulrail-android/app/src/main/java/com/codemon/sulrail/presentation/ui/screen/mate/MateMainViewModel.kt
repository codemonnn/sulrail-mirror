package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentListFilterEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummaryEntity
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

        val filterEntity = MateRecruitmentListFilterEntity(
            gender = currentFilter.genderFilter,
            // TODO-jh: 추후 필터 상태에 맞게 추가 매핑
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
private fun MateRecruitmentSummaryEntity.toUiModel(): MateSummaryData =
    MateSummaryData(
        recruitmentId = recruitmentId.toString(),
        title = title,
        period = "$startDate ~ $endDate",
        gender = when (genderFilter.uppercase()) {
            "MALE" -> "남성"
            "FEMALE" -> "여성"
            else -> "성별무관"
        },
        isLiked = bookmark,
        imageRes = R.drawable.logo
    )
