package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.usecase.schedule.GetSchedulesUseCase
import com.codemon.sulrail.presentation.ui.model.mate.MatePlanSelectUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MatePlanSelectViewModel @Inject constructor(
    private val getSchedulesUseCase: GetSchedulesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatePlanSelectUiState())
    val uiState: StateFlow<MatePlanSelectUiState> = _uiState.asStateFlow()

    init {
        // loadSchedules()
        initTestData()
    }

    private fun initTestData() {
        val testSchedules = listOf(
            Schedule(
                scheduleId = 1L,
                owner = BasicMember(
                    id = 1L,
                    profile = null,
                    nickname = "여행러버"
                ),
                title = "서울 - 구미 - 대구 - 부산 4박 5일",
                startDate = LocalDate.of(2025, 7, 28),
                endDate = LocalDate.of(2025, 8, 1),
                aiCreated = false,
                regionNames = listOf("서울", "구미", "대구", "부산"),
                createdAt = null,
                plans = null
            ),
            Schedule(
                scheduleId = 2L,
                owner = BasicMember(
                    id = 2L,
                    profile = null,
                    nickname = "기차여행"
                ),
                title = "전국 일주 기차 여행",
                startDate = LocalDate.of(2025, 3, 15),
                endDate = LocalDate.of(2025, 3, 25),
                aiCreated = true,
                regionNames = listOf("서울", "대전", "대구", "부산"),
                createdAt = null,
                plans = null
            ),
            Schedule(
                scheduleId = 3L,
                owner = BasicMember(
                    id = 3L,
                    profile = null,
                    nickname = "맛집탐험가"
                ),
                title = "남부 지방 맛집 투어",
                startDate = LocalDate.of(2025, 5, 10),
                endDate = LocalDate.of(2025, 5, 17),
                aiCreated = false,
                regionNames = listOf("서울", "대전", "대구", "광주", "부산"),
                createdAt = null,
                plans = null
            ),
            Schedule(
                scheduleId = 4L,
                owner = BasicMember(
                    id = 4L,
                    profile = null,
                    nickname = "동해바다"
                ),
                title = "동해안 해안 기차 여행",
                startDate = LocalDate.of(2025, 7, 1),
                endDate = LocalDate.of(2025, 7, 10),
                aiCreated = false,
                regionNames = listOf("서울", "강릉", "동해", "포항", "부산", "여수"),
                createdAt = null,
                plans = null
            ),
            Schedule(
                scheduleId = 5L,
                owner = BasicMember(
                    id = 5L,
                    profile = null,
                    nickname = "호남여행"
                ),
                title = "호남선 완주 여행",
                startDate = LocalDate.of(2025, 9, 20),
                endDate = LocalDate.of(2025, 9, 30),
                aiCreated = true,
                regionNames = listOf("서울", "대전", "익산", "광주", "목포", "순천", "여수"),
                createdAt = null,
                plans = null
            ),
            Schedule(
                scheduleId = 5L,
                owner = BasicMember(
                    id = 5L,
                    profile = null,
                    nickname = "호남여행"
                ),
                title = "호남선 완주 여행",
                startDate = LocalDate.of(2025, 9, 20),
                endDate = LocalDate.of(2025, 9, 30),
                aiCreated = true,
                regionNames = listOf("서울", "대전", "익산", "광주", "목포", "순천", "여수"),
                createdAt = null,
                plans = null
            ),
            Schedule(
                scheduleId = 5L,
                owner = BasicMember(
                    id = 5L,
                    profile = null,
                    nickname = "호남여행"
                ),
                title = "호남선 완주 여행",
                startDate = LocalDate.of(2025, 9, 20),
                endDate = LocalDate.of(2025, 9, 30),
                aiCreated = true,
                regionNames = listOf("서울", "대전", "익산", "광주", "목포", "순천", "여수"),
                createdAt = null,
                plans = null
            )
        )

        _uiState.update {
            it.copy(
                schedules = testSchedules,
                isLoading = false,
                error = null
            )
        }
    }

    private fun loadSchedules() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val filter = ScheduleSearchFilter()
                val result = getSchedulesUseCase(filter)
                
                result.fold(
                    onSuccess = { schedules ->
                        _uiState.update { 
                            it.copy(
                                schedules = schedules,
                                isLoading = false
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                error = exception.message ?: "일정을 불러오는데 실패했습니다",
                                isLoading = false
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = e.message ?: "일정을 불러오는데 실패했습니다",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun retryLoadSchedules() {
        loadSchedules()
    }
}