package com.codemon.sulrail.presentation.ui.screen.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.schedule.MateScheduleCreate
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.usecase.schedule.CreateMateScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetSchedulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatScheduleSelectViewModel @Inject constructor(
    private val getSchedulesUseCase: GetSchedulesUseCase,
    private val createMateScheduleUseCase: CreateMateScheduleUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatScheduleSelectUiState(
        mateRecruitmentId = savedStateHandle.get<Long>("mateRecruitmentId") ?: 0L
    ))
    val uiState: StateFlow<ChatScheduleSelectUiState> = _uiState.asStateFlow()

    init {
        loadSchedules()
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

    fun createMateSchedule(scheduleId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val mateScheduleCreate = MateScheduleCreate(
                    scheduleId = scheduleId,
                    mateRecruitmentId = uiState.value.mateRecruitmentId
                )
                
                val result = createMateScheduleUseCase(mateScheduleCreate)
                
                result.fold(
                    onSuccess = {
                        _uiState.update { it.copy(isLoading = false) }
                        onComplete()
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                error = exception.message ?: "동행 스케줄 추가에 실패했습니다",
                                isLoading = false
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = e.message ?: "동행 스케줄 추가에 실패했습니다",
                        isLoading = false
                    )
                }
            }
        }
    }
}