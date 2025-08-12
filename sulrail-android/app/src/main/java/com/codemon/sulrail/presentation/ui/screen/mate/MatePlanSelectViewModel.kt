package com.codemon.sulrail.presentation.ui.screen.mate

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.usecase.schedule.GetScheduleDetailUseCase
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.codemon.sulrail.presentation.util.ScheduleDetailUiMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

private const val TAG = "MatePlanSelectViewModel"

@HiltViewModel
class MatePlanSelectViewModel @Inject constructor(
    private val getScheduleDetailUseCase: GetScheduleDetailUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatePlanSelectUiState(
        scheduleId = savedStateHandle.get<Long>("scheduleId") ?: 0L,
    ))
    val uiState: StateFlow<MatePlanSelectUiState> = _uiState.asStateFlow()

    init {
        loadScheduleDetail()
    }

    /**
     * 스케줄 상세 정보를 로딩하여 UI 상태 업데이트
     */
    fun loadScheduleDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = getScheduleDetailUseCase(uiState.value.scheduleId)
                result.fold(
                    onSuccess = { schedule ->
                        Log.d(TAG, "loadScheduleDetail: Successfully loaded schedule: ${schedule.title}")
                        val allItems = ScheduleDetailUiMapper.mapScheduleToItems(schedule)
                        val itemsByDay = allItems.groupBy { it.dayIndex }
                        
                        _uiState.update { it.copy(
                            isLoading = false,
                            schedule = schedule,
                            scheduleTitle = schedule.title,
                            startDate = schedule.startDate.toString().replace("-", "."),
                            endDate = schedule.endDate.toString().replace("-", "."),
                            totalDays = try {
                                ScheduleDetailUiMapper.calculateTotalDays(schedule.startDate, schedule.endDate)
                            } catch (e: Exception) {
                                1
                            },
                            allScheduleItems = allItems,
                            scheduleItemsByDay = itemsByDay
                        )}
                    },
                    onFailure = { error ->
                        Log.d(TAG, "loadScheduleDetail: Failed to load schedule: ${error.message}")
                        _uiState.update { it.copy(
                            isLoading = false,
                            errorMessage = "일정을 불러오는 데 실패했습니다: ${error.message}"
                        )}
                    }
                )
            } catch (e: Exception) {
                Log.d(TAG, "loadScheduleDetail: Exception loading schedule: ${e.message}")
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e.message
                )}
            }
        }
    }

    /**
     * 플랜 선택 처리 - FIFO 기반 로직
     */
    fun selectPlan(item: ScheduleDetailItem) {
        val currentState = _uiState.value
        val currentSelectedIds = currentState.selectedPlanIds
        
        // 이미 선택된 플랜을 다시 클릭한 경우 -> 선택 해제
        if (currentSelectedIds.contains(item.id)) {
            val newSelectedIds = currentSelectedIds.filter { it != item.id }
            updateSelectionState(newSelectedIds)
            Log.d(TAG, "selectPlan: Deselected plan: ${item.title}")
            return
        }
        
        // 새로운 플랜 선택
        val newSelectedIds = if (currentSelectedIds.size >= 2) {
            // 이미 2개가 선택된 경우: 첫 번째 제거, 두 번째를 첫 번째로, 새 선택을 두 번째로
            listOf(currentSelectedIds[1], item.id)
        } else {
            // 0~1개 선택된 경우: 새 선택 추가
            currentSelectedIds + item.id
        }
        
        updateSelectionState(newSelectedIds)
        Log.d(TAG, "selectPlan: Selected plan: ${item.title}, current selections: $newSelectedIds")
    }
    
    /**
     * 선택 상태 업데이트 및 시작/종료 플랜 계산
     */
    private fun updateSelectionState(selectedIds: List<String>) {
        val currentState = _uiState.value
        val allItems = currentState.allScheduleItems
        
        if (selectedIds.size == 0) {
            // 선택된 것이 없는 경우
            _uiState.update { it.copy(
                selectedPlanIds = selectedIds,
                selectedStartPlan = null,
                selectedEndPlan = null,
                rangePlanIds = emptySet()
            )}
            return
        } else if (selectedIds.size == 1) {
            // 1개만 선택된 경우 - 첫 번째 선택한 플랜에 하이라이트 표시
            val selectedPlan = allItems.find { it.id == selectedIds[0] }
            _uiState.update { it.copy(
                selectedPlanIds = selectedIds,
                selectedStartPlan = selectedPlan, // 첫 번째 선택을 시작 플랜으로 임시 설정
                selectedEndPlan = null,
                rangePlanIds = if (selectedPlan != null) setOf(selectedPlan.id) else emptySet()
            )}
            return
        }
        
        // 2개 선택된 경우: 위치 기반으로 시작/종료 결정
        val selectedPlans = selectedIds.mapNotNull { id -> 
            allItems.find { it.id == id }
        }.sortedWith(compareBy<ScheduleDetailItem> { it.dayIndex }.thenBy { it.sequence })
        
        if (selectedPlans.size == 2) {
            val startPlan = selectedPlans[0] // 더 위쪽 (이른 날짜, 이른 순서)
            val endPlan = selectedPlans[1]   // 더 아래쪽 (늦은 날짜, 늦은 순서)
            
            // 시작~종료 사이의 모든 플랜 ID 계산
            val rangePlans = calculateRangePlans(startPlan, endPlan, allItems)
            
            _uiState.update { it.copy(
                selectedPlanIds = selectedIds,
                selectedStartPlan = startPlan,
                selectedEndPlan = endPlan,
                rangePlanIds = rangePlans
            )}
        }
    }
    
    /**
     * 시작 플랜과 종료 플랜 사이의 모든 플랜 ID를 계산
     */
    private fun calculateRangePlans(
        startPlan: ScheduleDetailItem, 
        endPlan: ScheduleDetailItem, 
        allItems: List<ScheduleDetailItem>
    ): Set<String> {
        return allItems.filter { item ->
            // 시작 플랜의 위치부터 종료 플랜의 위치까지의 모든 플랜
            val itemPosition = item.dayIndex * 1000 + item.sequence // 위치 계산을 위한 가중치
            val startPosition = startPlan.dayIndex * 1000 + startPlan.sequence
            val endPosition = endPlan.dayIndex * 1000 + endPlan.sequence
            
            itemPosition in startPosition..endPosition
        }.map { it.id }.toSet()
    }

    /**
     * 선택된 플랜들 초기화
     */
    fun clearSelections() {
        _uiState.update { it.copy(
            selectedPlanIds = emptyList(),
            selectedStartPlan = null,
            selectedEndPlan = null,
            rangePlanIds = emptySet()
        )}
    }

    /**
     * 에러 메시지 제거
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * 날짜별로 그룹핑된 섹션 아이템 생성
     */
    fun getDaySectionItems(): List<DaySectionItem> {
        val currentState = _uiState.value
        return currentState.scheduleItemsByDay.toSortedMap().map { (dayIndex, items) ->
            val dateString = formatDateString(currentState.startDate, dayIndex)
            val dayOfWeek = getDayOfWeek(currentState.startDate, dayIndex)
            
            DaySectionItem(
                dayIndex = dayIndex,
                dateString = dateString,
                dayOfWeek = dayOfWeek,
                items = items.sortedBy { it.sequence }
            )
        }
    }

    /**
     * 날짜 형식 변환 함수
     */
    private fun formatDateString(startDate: String, dayOffset: Int): String {
        return try {
            val parts = startDate.split(".")
            if (parts.size >= 3) {
                val year = parts[0].toInt()
                val month = parts[1].toInt()
                val day = parts[2].toInt()
                
                val calendar = Calendar.getInstance()
                calendar.set(year, month - 1, day)
                calendar.add(Calendar.DAY_OF_MONTH, dayOffset)
                
                "${calendar.get(Calendar.MONTH) + 1}월 ${calendar.get(Calendar.DAY_OF_MONTH)}일"
            } else {
                startDate
            }
        } catch (e: Exception) {
            startDate
        }
    }

    /**
     * 요일 구하기
     */
    private fun getDayOfWeek(startDate: String, dayOffset: Int): String {
        return try {
            val parts = startDate.split(".")
            if (parts.size >= 3) {
                val year = parts[0].toInt()
                val month = parts[1].toInt()
                val day = parts[2].toInt()
                
                val calendar = Calendar.getInstance()
                calendar.set(year, month - 1, day)
                calendar.add(Calendar.DAY_OF_MONTH, dayOffset)
                
                when (calendar.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.SUNDAY -> "일요일"
                    Calendar.MONDAY -> "월요일"
                    Calendar.TUESDAY -> "화요일"
                    Calendar.WEDNESDAY -> "수요일"
                    Calendar.THURSDAY -> "목요일"
                    Calendar.FRIDAY -> "금요일"
                    Calendar.SATURDAY -> "토요일"
                    else -> ""
                }
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }
}