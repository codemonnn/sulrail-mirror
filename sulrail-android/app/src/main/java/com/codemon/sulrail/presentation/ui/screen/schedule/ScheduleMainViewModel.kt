package com.codemon.sulrail.presentation.ui.screen.schedule

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.local.UserDataManager
import com.codemon.sulrail.domain.usecase.schedule.GetAiRecommendedCoursesUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetCurrentSchedulesUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetTravelChecklistUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdateChecklistItemUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetSchedulesUseCase
import com.codemon.sulrail.domain.usecase.schedule.DeleteScheduleUseCase
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ScheduleMainViewModel"
@HiltViewModel
class ScheduleMainViewModel @Inject constructor(
    private val getCurrentSchedulesUseCase: GetCurrentSchedulesUseCase,
    private val getAiRecommendedCoursesUseCase: GetAiRecommendedCoursesUseCase,
    private val getTravelChecklistUseCase: GetTravelChecklistUseCase,
    private val updateChecklistItemUseCase: UpdateChecklistItemUseCase,
    private val getSchedulesUseCase: GetSchedulesUseCase,
    private val deleteScheduleUseCase: DeleteScheduleUseCase,
    private val tokenManager: TokenManager // 실제 TokenManager 사용
    private val userDataManager: UserDataManager

) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleMainUiState())
    val uiState: StateFlow<ScheduleMainUiState> = _uiState.asStateFlow()

    init {
        loadScheduleData()
    }

    private fun loadScheduleData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val memberId = userDataManager.getMemberId() ?: 1L
                _uiState.update { it.copy(currentMemberId = memberId) }

                // 스케줄 목록을 실제 API로 조회
                val filter = ScheduleSearchFilter() // 기본 필터
                val schedulesResult = getSchedulesUseCase(filter)
                
                schedulesResult.fold(
                    onSuccess = { schedules ->
                        Log.d(TAG, "loadScheduleData: Successfully loaded ${schedules.size} schedules")
                    },
                    onFailure = { error ->
                        Log.d(TAG, "Failed to load schedules: ${error.message}")
                    }
                )
                
                // 변환: Schedule -> ScheduleWithDetails (간단하게)
                val currentSchedules = schedulesResult.getOrNull()?.map { schedule ->
                    com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails(
                        schedule = schedule,
                        owner = com.codemon.sulrail.domain.entity.Member(
                            memberId = schedule.owner.id,
                            username = "user", // BasicMember에는 username이 없으므로 기본값
                            password = "",
                            googleEmail = null,
                            kakaoEmail = null,
                            name = schedule.owner.nickname, // name 대신 nickname 사용
                            phone = "",
                            birthDate = "",
                            gender = com.codemon.sulrail.domain.entity.Gender.MALE,
                            nickname = schedule.owner.nickname,
                            profile = schedule.owner.profile,
                            introduction = null,
                            mbti = com.codemon.sulrail.domain.entity.MBTI.INFP,
                            createdAt = "",
                            updatedAt = ""
                        ),
                        planCount = schedule.plans?.size ?: 0,
                        trainCount = schedule.plans?.count { it.javaClass.simpleName.contains("Train") } ?: 0,
                        route = schedule.regionNames.joinToString(" → ")
                    )
                } ?: emptyList()

                Log.d(TAG, "loadScheduleData: Converted ${currentSchedules.size} schedules for UI")

                val aiCourses = getAiRecommendedCoursesUseCase()

                // 체크리스트는 로컬에서 즉시 가져오기
                val checklist = getTravelChecklistUseCase()

                _uiState.update { it.copy(
                    currentSchedules = currentSchedules,
                    aiRecommendedCourses = aiCourses,
                    travelChecklist = checklist,
                    isLoading = false
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    error = e.message,
                    isLoading = false
                ) }
            }
        }
    }

    fun onChecklistItemToggle(id: String, isCompleted: Boolean) {
        // 로컬 상태 즉시 업데이트
        val updatedChecklist = _uiState.value.travelChecklist.map { item ->
            if (item.id == id) item.copy(isCompleted = isCompleted) else item
        }

        _uiState.update { it.copy(
            travelChecklist = updatedChecklist
        ) }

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
    
    fun refreshSchedules() {
        loadScheduleData()
    }
    
    fun deleteSchedule(scheduleId: Long) {
        viewModelScope.launch {
            try {
                val result = deleteScheduleUseCase(scheduleId)
                result.fold(
                    onSuccess = {
                        println("DEBUG: Schedule deleted successfully")
                        // 삭제 성공 시 목록 새로고침 및 Toast 메시지
                        _uiState.update { it.copy(
                            toastMessage = "일정이 성공적으로 삭제되었습니다."
                        ) }
                        loadScheduleData()
                    },
                    onFailure = { error ->
                        Log.d(TAG, "deleteSchedule: Failed to delete schedule: ${error.message}")
                        _uiState.update { it.copy(
                            toastMessage = "일정 삭제에 실패했습니다."
                        ) }
                    }
                )
            } catch (e: Exception) {
                Log.d(TAG, "deleteSchedule: Exception while deleting schedule: ${e.message}")
                _uiState.update { it.copy(
                    toastMessage = "일정 삭제 중 오류가 발생했습니다."
                ) }
            }
        }
    }
    
    fun clearToastMessage() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
