package com.codemon.sulrail.presentation.ui.screen.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.local.TokenManager
import com.codemon.sulrail.domain.usecase.schedule.GetAiRecommendedCoursesUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetCurrentSchedulesUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetTravelChecklistUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdateChecklistItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ScheduleMainViewModel @Inject constructor(
    private val getCurrentSchedulesUseCase: GetCurrentSchedulesUseCase,
    private val getAiRecommendedCoursesUseCase: GetAiRecommendedCoursesUseCase,
    private val getTravelChecklistUseCase: GetTravelChecklistUseCase,
    private val updateChecklistItemUseCase: UpdateChecklistItemUseCase,
    private val tokenManager: TokenManager // 실제 TokenManager 사용
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleMainUiState())
    val uiState: StateFlow<ScheduleMainUiState> = _uiState.asStateFlow()

    init {
        loadScheduleData()
    }

    private fun loadScheduleData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val memberId = tokenManager.getMemberId() ?: 1L
                _uiState.value = _uiState.value.copy(currentMemberId = memberId)

                // API 호출 (더미데이터 반환)
                val currentSchedules = getCurrentSchedulesUseCase(memberId)
                val aiCourses = getAiRecommendedCoursesUseCase()

                // 체크리스트는 로컬에서 즉시 가져오기
                val checklist = getTravelChecklistUseCase()

                _uiState.value = _uiState.value.copy(
                    currentSchedules = currentSchedules,
                    aiRecommendedCourses = aiCourses,
                    travelChecklist = checklist,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message,
                    isLoading = false
                )
            }
        }
    }

    fun onChecklistItemToggle(id: String, isCompleted: Boolean) {
        // 로컬 상태 즉시 업데이트
        val updatedChecklist = _uiState.value.travelChecklist.map { item ->
            if (item.id == id) item.copy(isCompleted = isCompleted) else item
        }

        _uiState.value = _uiState.value.copy(
            travelChecklist = updatedChecklist
        )

        // 로컬 저장소에 상태 저장
        updateChecklistItemUseCase(id, isCompleted)
    }

    fun onCreateScheduleClick() {
        // TODO: 일정 생성 화면으로 네비게이션
    }

    fun onAiCourseRecommendationClick() {
        // TODO: AI 코스 추천 화면으로 네비게이션
    }

    fun onScheduleClick(scheduleId: Long) {
        // TODO: 일정 상세 화면으로 네비게이션
    }
}
