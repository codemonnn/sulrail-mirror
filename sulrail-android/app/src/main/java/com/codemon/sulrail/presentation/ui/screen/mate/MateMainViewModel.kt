package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.usecase.mate.CreateBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.DeleteBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.GetMateRecruitmentListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateViewModel @Inject constructor(
    private val getMateRecruitmentListUseCase: GetMateRecruitmentListUseCase,
    private val createBookmarkUseCase: CreateBookmarkUseCase,
    private val deleteBookmarkUseCase: DeleteBookmarkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateMainUiState())
    val uiState: StateFlow<MateMainUiState> = _uiState.asStateFlow()

    init {
        // 초기 데이터 로드
        loadMateRecruitments()
    }

    // 에러 메시지 초기화
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 동행목록 조회
    fun loadMateRecruitments() {
        val filterEntity = MateRecruitmentSearchFilter(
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
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            getMateRecruitmentListUseCase(filterEntity)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        recruitments = response,
//                        hasNext = hasNext
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "동행 목록을 불러오는 중 오류가 발생했습니다."
                    )
                }
        }
    }

    // 북마크 토글
    fun toggleBookmark(recruitmentId: Long) {
        val currentRecruitment = _uiState.value.recruitments.find { it.mateRecruitmentId == recruitmentId }
        if (currentRecruitment == null) return

        viewModelScope.launch {
            if (currentRecruitment.bookmark) {
                deleteBookmarkUseCase(recruitmentId)
                    .onSuccess {
                        updateBookmarkStatus(recruitmentId, false)
                    }
                    .onFailure {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "북마크 제거 중 오류가 발생했습니다."
                        )
                    }
            } else {
                createBookmarkUseCase(recruitmentId)
                    .onSuccess {
                        updateBookmarkStatus(recruitmentId, true)
                    }
                    .onFailure {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "북마크 추가 중 오류가 발생했습니다."
                        )
                    }
            }
        }
    }

    private fun updateBookmarkStatus(recruitmentId: Long, isBookmarked: Boolean) {
        val updatedRecruitments = _uiState.value.recruitments.map { recruitment ->
            if (recruitment.mateRecruitmentId == recruitmentId) {
                recruitment.copy(bookmark = isBookmarked)
            } else {
                recruitment
            }
        }
        _uiState.value = _uiState.value.copy(recruitments = updatedRecruitments)
    }
}
