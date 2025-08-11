package com.codemon.sulrail.presentation.ui.screen.schedule

import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.presentation.ui.component.map.*
import com.codemon.sulrail.presentation.theme.primaryLight
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.CameraPositionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.usecase.schedule.GetScheduleDetailUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdatePlanSequenceUseCase
import com.codemon.sulrail.domain.usecase.schedule.DeletePlanUseCase
import com.codemon.sulrail.domain.usecase.schedule.CreatePlacePlanUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdatePlacePlanUseCase
import com.codemon.sulrail.domain.entity.schedule.plan.PlanSequenceUpdate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanUpdate
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

private const val TAG = "ScheduleDetailViewModel"
@HiltViewModel
class ScheduleDetailViewModel @Inject constructor(
    private val getScheduleDetailUseCase: GetScheduleDetailUseCase,
    private val updatePlanSequenceUseCase: UpdatePlanSequenceUseCase,
    private val deletePlanUseCase: DeletePlanUseCase,
    private val createPlacePlanUseCase: CreatePlacePlanUseCase,
    private val updatePlacePlanUseCase: UpdatePlacePlanUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleDetailUiState())
    val uiState: StateFlow<ScheduleDetailUiState> = _uiState.asStateFlow()


    fun loadScheduleDetail(scheduleId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = getScheduleDetailUseCase(scheduleId.toLongOrNull() ?: 0L)
                result.fold(
                    onSuccess = { schedule ->
                        Log.d(TAG, "loadScheduleDetail: Successfully loaded schedule: ${schedule.title}")
                        convertScheduleToItems(schedule)
                        _uiState.update { it.copy(
                            isLoading = false,
                            schedule = schedule,
                            scheduleTitle = schedule.title,
                            startDate = schedule.startDate.toString().replace("-", "."),
                            endDate = schedule.endDate.toString().replace("-", "."),
                            totalDays = try {
                                calculateTotalDays(schedule.startDate, schedule.endDate)
                            } catch (e: Exception) {
                                1
                            }
                        ) }
                    },
                    onFailure = { error ->
                        Log.d(TAG, "loadScheduleDetail: Failed to load schedule: ${error.message}")
                        _uiState.update { it.copy(
                            isLoading = false,
                            errorMessage = "일정을 불러오는 데 실패했습니다: ${error.message}"
                        ) }
                    }
                )

            } catch (e: Exception) {
                Log.d(TAG, "loadScheduleDetail: Exception loading schedule: ${e.message}")
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e.message
                ) }
            }
        }
    }

    /**
     * 플랜 순서 변경 시 스케줄 reload
     */
    fun reloadScheduleDetail(scheduleId: String, maintainDayIndex: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = getScheduleDetailUseCase(scheduleId.toLongOrNull() ?: 0L)
                result.fold(
                    onSuccess = { schedule ->
                        Log.d(TAG, "reloadScheduleDetail: Successfully reloaded schedule: ${schedule.title}, maintaining day: $maintainDayIndex")
                        convertScheduleToItems(schedule, maintainDayIndex)
                        _uiState.update { it.copy(
                            isLoading = false,
                            scheduleTitle = schedule.title,
                            startDate = schedule.startDate.toString().replace("-", "."),
                            endDate = schedule.endDate.toString().replace("-", "."),
                            totalDays = try {
                                calculateTotalDays(schedule.startDate, schedule.endDate)
                            } catch (e: Exception) {
                                1
                            }
                        ) }
                    },
                    onFailure = { error ->
                        Log.d(TAG, "reloadScheduleDetail: Failed to reload schedule: ${error.message}")
                        _uiState.update { it.copy(
                            isLoading = false,
                            errorMessage = "일정을 다시 불러오는 데 실패했습니다: ${error.message}"
                        ) }
                    }
                )

            } catch (e: Exception) {
                Log.d(TAG, "reloadScheduleDetail: Exception reloading schedule: ${e.message}")
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = e.message
                ) }
            }
        }
    }

    /**
     * Schedule 엔티티를 ScheduleDetailItem 목록으로 변환
     */

    private fun convertScheduleToItems(schedule: Schedule, maintainDayIndex: Int = 0) {
        val scheduleItems = mutableListOf<ScheduleDetailItem>()

        schedule.plans?.forEachIndexed { index, plan ->
            try {
                val item = when (plan) {
                    is Plan.PlacePlan -> {
                        Log.d(TAG, "convertScheduleToItems: 장소 플랜 -> $plan")
                        val placeType = when (plan.place.firstCategory.lowercase()) {
                            "명소" -> ScheduleItemType.ATTRACTION
                            "가게" -> ScheduleItemType.SHOP
                            "음식점" -> ScheduleItemType.RESTAURANT
                            "축제" -> ScheduleItemType.FESTIVAL
                            "숙소" -> ScheduleItemType.ACCOMMODATION
                            "시장" -> ScheduleItemType.MARKET
                            else -> ScheduleItemType.ATTRACTION // 기본값
                        }

                        Log.d(TAG, "convertScheduleToItems: PlacePlan ID매핑 - 서버 plan.id: ${plan.id} → UI item.id: ${plan.id}")
                        ScheduleDetailItem(
                            id = "${plan.id}",
                            type = placeType,
                            title = plan.place.name,
                            subtitle = "${plan.place.firstCategory} · ${plan.place.secondCategory}",
                            address = plan.place.streetAddress,
                            time = plan.startTime?.toString(),
                            sequence = index,
                            dayIndex = calculateDayIndex(schedule.startDate, plan.date),
                            latitude = plan.place.latitude,
                            longitude = plan.place.longitude,
                            isCompleted = false
                        )
                    }
                    is Plan.TrainPlan -> {
                        Log.d(TAG, "convertScheduleToItems: 기차 플랜 -> $plan")
                        Log.d(TAG, "convertScheduleToItems: TrainPlan ID매핑 - 서버 plan.id: ${plan.id} → UI item.id: ${plan.id}")
                        ScheduleDetailItem(
                            id = "${plan.id}",
                            type = ScheduleItemType.TRAIN,
                            title = "${plan.departureStation.name}-${plan.arrivalStation.name}",
                            subtitle = plan.trainType,
                            time = plan.startTime?.toString() ?: try {
                                plan.departureTime.toLocalTime().toString()
                            } catch (e: Exception) {
                                ""
                            },
                            sequence = index,
                            dayIndex = calculateDayIndex(schedule.startDate, plan.date),
                            trainInfo = TrainInfo(
                                trainNumber = plan.trainType,
                                departureTime = try {
                                    plan.departureTime.toLocalTime().toString()
                                } catch (e: Exception) {
                                    "Unknown"
                                },
                                arrivalTime = try {
                                    plan.arrivalTime.toLocalTime().toString()
                                } catch (e: Exception) {
                                    "Unknown"
                                },
                                duration = try {
                                    "${java.time.Duration.between(plan.departureTime, plan.arrivalTime).toMinutes()}분"
                                } catch (e: Exception) {
                                    "Unknown"
                                },
                                trainType = plan.trainType
                            ),
                            isCompleted = false
                        )
                    }
                    is Plan.CustomPlan -> {
                        Log.d(TAG, "convertScheduleToItems: 커스텀 플랜 -> $plan")
                        Log.d(TAG, "convertScheduleToItems: CustomPlan ID매핑 - 서버 plan.id: ${plan.id} → UI item.id: ${plan.id}")
                        ScheduleDetailItem(
                            id = "${plan.id}",
                            type = ScheduleItemType.CUSTOM,
                            title = plan.title,
                            subtitle = "나만의 장소",
                            address = plan.address,
                            description = plan.content,
                            time = plan.startTime?.toString(),
                            sequence = index,
                            dayIndex = calculateDayIndex(schedule.startDate, plan.date),
                            latitude = plan.latitude,
                            longitude = plan.longitude,
                            isCompleted = false
                        )
                    }
                }
                scheduleItems.add(item)
            } catch (e: Exception) {
                Log.e(TAG, "convertScheduleToItems: Error processing plan at index $index", e)
                // 오류가 발생한 plan은 건너뛰고 계속 진행
            }
        }

        // UI 상태 업데이트
        val scheduleItemsByDay = scheduleItems.groupBy { it.dayIndex }
        val currentDayItems = scheduleItemsByDay[maintainDayIndex] ?: emptyList()
        val markers = createMarkersFromScheduleItems(currentDayItems)
        val routes = createRoutesFromMarkers(markers)

        // 빈 상태일 때 남한 전체를 보여주는 지도 상태 설정
        val defaultMapState = if (markers.isEmpty()) {
            MapState(
                showMarkers = true,
                showRoutes = true,
                selectedMarkerId = null,
                markerTypeFilter = null,
                cameraPosition = CameraPosition.fromLatLngZoom(
                    LatLng(36.5, 127.5), // 남한 전체 보기
                    7f
                )
            )
        } else {
            _uiState.value.mapState
        }

        _uiState.update { it.copy(
            allScheduleItems = scheduleItems,
            scheduleItems = currentDayItems,
            scheduleItemsByDay = scheduleItemsByDay,
            markers = markers,
            routes = routes,
            currentDayIndex = maintainDayIndex,
            mapState = defaultMapState
        ) }
    }

    /**
     * 시작 날짜와 계획 날짜 사이의 일 차이를 계산
     */
    private fun calculateDayIndex(startDate: LocalDate, planDate: LocalDate): Int {
        return ChronoUnit.DAYS.between(startDate, planDate).toInt()
    }

    /**
     * 총 일수 계산
     */
    private fun calculateTotalDays(startDate: LocalDate, endDate: LocalDate): Int {
        return (ChronoUnit.DAYS.between(startDate, endDate) + 1).toInt()
    }



    private fun createMarkersFromScheduleItems(items: List<ScheduleDetailItem>): List<TravelMarker> {
        return items.mapIndexedNotNull { index, item ->
            if (item.latitude != null && item.longitude != null) {
                TravelMarker(
                    id = item.id,
                    position = LatLng(item.latitude, item.longitude),
                    title = item.title,
                    subtitle = item.subtitle,
                    type = when (item.type) {
                        ScheduleItemType.ATTRACTION -> MarkerType.ATTRACTION
                        ScheduleItemType.RESTAURANT -> MarkerType.RESTAURANT
                        ScheduleItemType.TRAIN -> MarkerType.TRAIN
                        ScheduleItemType.ACCOMMODATION -> MarkerType.HOTEL
                        else -> MarkerType.CUSTOM
                    },
                    number = index + 1, // 각 날짜별로 1부터 시작
                    isSelected = _uiState.value.selectedMarker?.id == item.id
                )
            } else null
        }
    }

    private fun createRoutesFromMarkers(markers: List<TravelMarker>): List<TravelRoute> {
        if (markers.size < 2) return emptyList()

        val routes = mutableListOf<TravelRoute>()

        for (i in 0 until markers.size - 1) {
            val currentMarker = markers[i]
            val nextMarker = markers[i + 1]

            val routePoints = MapUtils.createRoute(
                start = currentMarker.position,
                end = nextMarker.position
            )

            routes.add(
                TravelRoute(
                    id = "route_${i}",
                    points = routePoints,
                    color = when (nextMarker.type) {
                        MarkerType.TRAIN -> Color(0xFF4ECDC4)
                        MarkerType.RESTAURANT -> Color(0xFFFF6B6B)
                        else -> primaryLight
                    },
                    isDashed = nextMarker.type == MarkerType.TRAIN,
                    width = if (nextMarker.type == MarkerType.TRAIN) 6f else 5f
                )
            )
        }

        return routes
    }

    fun selectMarker(markerId: String, cameraPositionState: CameraPositionState? = null) {
        val marker = _uiState.value.markers.find { it.id == markerId }
        if (marker != null) {
            val updatedMarkers = _uiState.value.markers.map {
                it.copy(isSelected = it.id == markerId)
            }

            // 선택된 마커의 위치로 카메라 이동 (zoom level 고정)
            val newCameraPosition = CameraPosition.fromLatLngZoom(marker.position, 16f)

            _uiState.update { currentState -> currentState.copy(
                selectedMarker = marker,
                markers = updatedMarkers,
                shouldMaintainZoom = true, // zoom 유지 플래그 설정
                mapState = currentState.mapState.copy(
                    selectedMarkerId = markerId,
                    cameraPosition = newCameraPosition
                )
            ) }

            // CameraPositionState가 제공된 경우 직접 카메라 이동
            cameraPositionState?.let { cameraState ->
                viewModelScope.launch {
                    MapUtils.moveToLocation(
                        cameraState,
                        marker.position,
                        zoom = 16f
                    )
                }
            }
        }
    }

    fun updateMapState(newMapState: MapState) {
        val currentState = _uiState.value

        // zoom 유지가 필요한 경우, 카메라 위치 변경을 제한
        val finalMapState = if (currentState.shouldMaintainZoom && currentState.selectedMarker != null) {
            // 선택된 마커가 있고 zoom을 유지해야 하는 경우, zoom level과 위치를 고정
            val selectedMarkerPosition = currentState.selectedMarker.position
            val maintainedCameraPosition = CameraPosition.fromLatLngZoom(selectedMarkerPosition, 15f)
            newMapState.copy(cameraPosition = maintainedCameraPosition)
        } else {
            newMapState
        }

        _uiState.update { it.copy(mapState = finalMapState) }
    }

    fun onMapClick(latLng: LatLng) {
        val currentState = _uiState.value
        val updatedMarkers = currentState.markers.map {
            it.copy(isSelected = false)
        }

        // 지도 클릭 시 기본 zoom level로 복원
        val newCameraPosition = CameraPosition.fromLatLngZoom(latLng, 12f)

        _uiState.update { it.copy(
            selectedMarker = null,
            markers = updatedMarkers,
            shouldMaintainZoom = false, // zoom 유지 플래그 해제
            mapState = it.mapState.copy(
                selectedMarkerId = null,
                cameraPosition = newCameraPosition
            )
        ) }
    }

    fun toggleMapExpanded() {
        _uiState.update { it.copy(
            isMapExpanded = !it.isMapExpanded
        ) }
    }

    fun selectDay(dayIndex: Int) {
        if (dayIndex in 0 until _uiState.value.totalDays) {
            val currentState = _uiState.value
            // allScheduleItems에서 해당 day의 아이템들 필터링
            val dayItems = currentState.allScheduleItems.filter { it.dayIndex == dayIndex }
            val markers = createMarkersFromScheduleItems(dayItems)
            val routes = createRoutesFromMarkers(markers)

            // scheduleItemsByDay도 최신 상태로 업데이트
            val updatedItemsByDay = currentState.allScheduleItems.groupBy { it.dayIndex }

            // 빈 페이지일 때 남한 전체 보기로 지도 상태 설정
            val mapState = if (markers.isEmpty()) {
                MapState(
                    showMarkers = true,
                    showRoutes = true,
                    selectedMarkerId = null,
                    markerTypeFilter = null,
                    cameraPosition = CameraPosition.fromLatLngZoom(
                        LatLng(36.5, 127.5), // 남한 전체 보기
                        7f
                    )
                )
            } else {
                currentState.mapState.copy(
                    selectedMarkerId = null
                )
            }

            _uiState.update { it.copy(
                currentDayIndex = dayIndex,
                scheduleItems = dayItems,
                scheduleItemsByDay = updatedItemsByDay, // 최신 상태로 동기화
                markers = markers,
                routes = routes,
                selectedMarker = null, // 선택된 마커 초기화
                shouldMaintainZoom = false, // zoom 유지 플래그 해제
                mapState = mapState
            ) }
        }
    }

    fun toggleItemCompletion(itemId: String) {
        val currentState = _uiState.value

        Log.d(TAG, "toggleItemCompletion: toggleItemCompletion - itemId: $itemId")

        // allScheduleItems를 단일 소스로 업데이트 (가장 중요!)
        val updatedAllItems = currentState.allScheduleItems.map { item ->
            if (item.id == itemId) {
                item.copy(isCompleted = !item.isCompleted)
            } else item
        }

        // allScheduleItems에서 파생 데이터 생성
        val updatedScheduleItemsByDay = updatedAllItems.groupBy { it.dayIndex }
        val updatedCurrentDayItems = updatedScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

        _uiState.update { it.copy(
            allScheduleItems = updatedAllItems, // 단일 소스 업데이트
            scheduleItems = updatedCurrentDayItems, // 파생 데이터
            scheduleItemsByDay = updatedScheduleItemsByDay // 파생 데이터
        ) }
    }

    fun getDaysInfo(): List<DayInfo> {
        val dateFormat = SimpleDateFormat("MM.dd", Locale.getDefault())
        val dayFormat = SimpleDateFormat("E", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val currentState = _uiState.value

        // 시작 날짜 설정 (임시로 오늘 날짜 기준)
        return (0 until currentState.totalDays).map { index ->
            val date = dateFormat.format(calendar.time)
            val dayOfWeek = dayFormat.format(calendar.time)

            calendar.add(Calendar.DAY_OF_MONTH, 1)

            DayInfo(
                dayIndex = index,
                date = date,
                dayOfWeek = dayOfWeek,
                itemCount = currentState.scheduleItemsByDay[index]?.size ?: 0,
                isToday = index == currentState.currentDayIndex
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun restoreScheduleData(preservedItems: List<ScheduleDetailItem>) {
        Log.d(TAG, "restoreScheduleData: Restoring ${preservedItems.size} preserved items")
        val scheduleItemsByDay = preservedItems.groupBy { it.dayIndex }
        val currentDayItems = scheduleItemsByDay[_uiState.value.currentDayIndex] ?: emptyList()
        val markers = createMarkersFromScheduleItems(currentDayItems)
        val routes = createRoutesFromMarkers(markers)

        _uiState.update { it.copy(
            isLoading = false,
            allScheduleItems = preservedItems,
            scheduleItems = currentDayItems,
            scheduleItemsByDay = scheduleItemsByDay,
            markers = markers,
            routes = routes
        ) }
    }

    fun addSelectedPlace(place: com.codemon.sulrail.presentation.ui.screen.place.Place, targetDayIndex: Int = -1) {
        viewModelScope.launch {
            try {
                val currentState = _uiState.value
                val selectedDayIndex = if (targetDayIndex >= 0) targetDayIndex else currentState.currentDayIndex

                Log.d(TAG, "addSelectedPlace: ============= API 호출 시작 =============")
                Log.d(TAG, "addSelectedPlace: 장소 추가 - ${place.name} (placeId: ${place.id})")
                Log.d(TAG, "addSelectedPlace: 일정 ID: ${currentState.schedule?.scheduleId}, 대상 일차: $selectedDayIndex")

                // 스케줄 ID 체크
                val scheduleId = currentState.schedule?.scheduleId
                if (scheduleId == null) {
                    Log.e(TAG, "addSelectedPlace: 스케줄 ID가 없습니다")
                    _uiState.update { it.copy(errorMessage = "스케줄 정보가 없습니다") }
                    return@launch
                }

                // 날짜 계산 (스케줄 시작일 + 선택된 일차)
                val startDate = currentState.schedule.startDate
                val targetDate = startDate.plusDays(selectedDayIndex.toLong())

                Log.d(TAG, "addSelectedPlace: API 파라미터 - scheduleId: $scheduleId, placeId: ${place.id}, date: $targetDate")

                // PlacePlanCreate 객체 생성
                val placePlanCreate = PlacePlanCreate(
                    scheduleId = scheduleId,
                    placeId = place.id.toLongOrNull() ?: 0L,
                    date = targetDate,
                    startTime = null // 시간 정보 없음
                )

                // API 호출
                val result = createPlacePlanUseCase(placePlanCreate)

                result.fold(
                    onSuccess = { planId ->
                        Log.d(TAG, "addSelectedPlace: API 호출 성공 - 생성된 planId: $planId")

                        // API 호출이 성공하면 스케줄을 새로고침하여 서버에서 올바른 데이터를 받아옴
                        reloadScheduleDetail(scheduleId.toString(), selectedDayIndex)

                        Log.d(TAG, "addSelectedPlace: 스케줄 새로고침 요청 완료")
                    },
                    onFailure = { error ->
                        Log.e(TAG, "addSelectedPlace: API 호출 실패: ${error.message}")
                        _uiState.update { it.copy(errorMessage = "장소 추가에 실패했습니다: ${error.message}") }
                    }
                )

                Log.d(TAG, "addSelectedPlace: ============= API 호출 완료 =============")

            } catch (e: Exception) {
                Log.e(TAG, "addSelectedPlace: 예외 발생: ${e.message}")
                e.printStackTrace()
                _uiState.update { it.copy(errorMessage = "장소 추가 중 오류가 발생했습니다: ${e.message}") }
            }
        }
    }

    /**
     * Place Plan 시간 수정
     */
    fun updatePlacePlanTime(planId: String, newTimeString: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            
            // 원본 시간 값 저장
            val originalTimeValue = currentState.allScheduleItems.find { it.id == planId }?.time

            // 1. UI 상태 즉시 업데이트
            val updatedAllItems = currentState.allScheduleItems.map { item ->
                if (item.id == planId) {
                    item.copy(time = newTimeString)
                } else {
                    item
                }
            }
            val updatedScheduleItemsByDay = updatedAllItems.groupBy { it.dayIndex }
            val updatedCurrentDayItems = updatedScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

            _uiState.update {
                it.copy(
                    allScheduleItems = updatedAllItems,
                    scheduleItemsByDay = updatedScheduleItemsByDay,
                    scheduleItems = updatedCurrentDayItems
                )
            }

            // 2. 서버 API 호출 (백그라운드)
            try {
                Log.d(TAG, "updatePlacePlanTime: ============= 시간 수정 API 호출 시작 =============")
                Log.d(TAG, "updatePlacePlanTime: planId: $planId, 새로운 시간: '$newTimeString'")

                val newDateTime = if (newTimeString.isNotBlank()) {
                    try {
                        val timePattern = """^(\d+):(\d+)$""".toRegex()
                        val matchResult = timePattern.find(newTimeString.trim())

                        if (matchResult != null) {
                            val hour = matchResult.groupValues[1].toInt()
                            val minute = matchResult.groupValues[2].toInt()
                            
                            // 시간과 분 유효성 검사
                            if (hour in 0..23 && minute in 0..59) {
                                java.time.LocalDate.now().atTime(hour, minute)
                            } else {
                                Log.w(TAG, "updatePlacePlanTime: 잘못된 시간 범위: 시간=$hour, 분=$minute")
                                
                                // 원본 값으로 복원
                                val restoredAllItems = currentState.allScheduleItems.map { item ->
                                    if (item.id == planId) {
                                        item.copy(time = originalTimeValue)
                                    } else {
                                        item
                                    }
                                }
                                val restoredScheduleItemsByDay = restoredAllItems.groupBy { it.dayIndex }
                                val restoredCurrentDayItems = restoredScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

                                _uiState.update {
                                    it.copy(
                                        allScheduleItems = restoredAllItems,
                                        scheduleItemsByDay = restoredScheduleItemsByDay,
                                        scheduleItems = restoredCurrentDayItems,
                                        errorMessage = "잘못된 형식입니다."
                                    )
                                }
                                return@launch
                            }
                        } else {
                            Log.w(TAG, "updatePlacePlanTime: 잘못된 시간 형식: '$newTimeString'")
                            
                            // 원본 값으로 복원
                            val restoredAllItems = currentState.allScheduleItems.map { item ->
                                if (item.id == planId) {
                                    item.copy(time = originalTimeValue)
                                } else {
                                    item
                                }
                            }
                            val restoredScheduleItemsByDay = restoredAllItems.groupBy { it.dayIndex }
                            val restoredCurrentDayItems = restoredScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

                            _uiState.update {
                                it.copy(
                                    allScheduleItems = restoredAllItems,
                                    scheduleItemsByDay = restoredScheduleItemsByDay,
                                    scheduleItems = restoredCurrentDayItems,
                                    errorMessage = "잘못된 형식입니다."
                                )
                            }
                            return@launch
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "updatePlacePlanTime: 시간 파싱 오류: ${e.message}")
                        
                        // 원본 값으로 복원
                        val restoredAllItems = currentState.allScheduleItems.map { item ->
                            if (item.id == planId) {
                                item.copy(time = originalTimeValue)
                            } else {
                                item
                            }
                        }
                        val restoredScheduleItemsByDay = restoredAllItems.groupBy { it.dayIndex }
                        val restoredCurrentDayItems = restoredScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

                        _uiState.update {
                            it.copy(
                                allScheduleItems = restoredAllItems,
                                scheduleItemsByDay = restoredScheduleItemsByDay,
                                scheduleItems = restoredCurrentDayItems,
                                errorMessage = "잘못된 형식입니다."
                            )
                        }
                        return@launch
                    }
                } else {
                    null
                }

                Log.d(TAG, "updatePlacePlanTime: 변환된 시간: $newDateTime")

                val placePlanUpdate = PlacePlanUpdate(
                    planId = planId.toLongOrNull() ?: 0L,
                    startTime = newDateTime
                )

                val result = updatePlacePlanUseCase(placePlanUpdate)

                result.fold(
                    onSuccess = {
                        Log.d(TAG, "updatePlacePlanTime: API 호출 성공")
                        // 성공 시 추가 작업 불필요 (이미 UI는 업데이트됨)
                    },
                    onFailure = { error ->
                        Log.e(TAG, "updatePlacePlanTime: API 호출 실패: ${error.message}")
                        _uiState.update { it.copy(errorMessage = "시간 수정에 실패했습니다: ${error.message}") }
                        // API 실패 시 원래 상태로 롤백 (선택적)
                        _uiState.update {
                            it.copy(
                                allScheduleItems = currentState.allScheduleItems,
                                scheduleItemsByDay = currentState.scheduleItemsByDay,
                                scheduleItems = currentState.scheduleItems
                            )
                        }
                    }
                )
                Log.d(TAG, "updatePlacePlanTime: ============= 시간 수정 API 호출 완료 =============")

            } catch (e: Exception) {
                Log.e(TAG, "updatePlacePlanTime: 예외 발생: ${e.message}")
                e.printStackTrace()
                _uiState.update { it.copy(errorMessage = "시간 수정 중 오류가 발생했습니다: ${e.message}") }
                // 예외 발생 시 원래 상태로 롤백 (선택적)
                _uiState.update {
                    it.copy(
                        allScheduleItems = currentState.allScheduleItems,
                        scheduleItemsByDay = currentState.scheduleItemsByDay,
                        scheduleItems = currentState.scheduleItems
                    )
                }
            }
        }
    }


    /**
     * 모드 설정 함수들
     */

    fun setFromAiRecommendation(isFromAi: Boolean) {
        _uiState.update { it.copy(
            isFromAiRecommendation = isFromAi,
            isAiSelectionMode = isFromAi
        ) }
    }

    fun setFromScheduleMain(isFromMain: Boolean) {
        _uiState.update { it.copy(
            isFromScheduleMain = isFromMain
        ) }
    }

    fun onAiSelectionConfirmed() {
        _uiState.update { it.copy(isAiSelectionMode = false) }
    }

    /**
     *  일정 추가 context menu 관련
     */
    fun toggleAddScheduleMenu() {
        _uiState.update { it.copy(showAddScheduleMenu = !it.showAddScheduleMenu) }
    }

    fun hideAddScheduleMenu() {
        _uiState.update { it.copy(showAddScheduleMenu = false) }
    }

    /**
     * 일정 조정 모드 관련
     */
    fun toggleScheduleAdjustMode() {
        _uiState.update { it.copy(
            isScheduleAdjustMode = !it.isScheduleAdjustMode,
            selectedItemsForEdit = emptySet(),
            selectedItemForAdjust = null
        ) }
    }

    /**
     * 일정 조정 모드에서 단일 아이템 선택
     */
    fun selectItemForAdjust(itemId: String) {
        _uiState.update { it.copy(
            selectedItemForAdjust = if (it.selectedItemForAdjust == itemId) null else itemId
        ) }
    }

    /**
     * 일정 당기기/미루기 기능
     */
    fun moveDayEarlier() {
        val currentState = _uiState.value
        val selectedItemId = currentState.selectedItemForAdjust

        if (selectedItemId != null && currentState.currentDayIndex > 0) {
            // 선택된 아이템을 이전 날로 이동
            moveItemToDay(selectedItemId, currentState.currentDayIndex - 1)
        } else if (selectedItemId == null && currentState.currentDayIndex > 0) {
            // 아이템이 선택되지 않은 경우 전체 날짜 이동
            selectDay(currentState.currentDayIndex - 1)
        }
    }

    fun moveDayLater() {
        val currentState = _uiState.value
        val selectedItemId = currentState.selectedItemForAdjust

        if (selectedItemId != null && currentState.currentDayIndex < currentState.totalDays - 1) {
            // 선택된 아이템을 다음 날로 이동
            moveItemToDay(selectedItemId, currentState.currentDayIndex + 1)
        } else if (selectedItemId == null && currentState.currentDayIndex < currentState.totalDays - 1) {
            // 아이템이 선택되지 않은 경우 전체 날짜 이동
            selectDay(currentState.currentDayIndex + 1)
        }
    }

    /**
     * 특정 아이템을 다른 날로 이동
     */
    private fun moveItemToDay(itemId: String, targetDayIndex: Int) {
        val currentState = _uiState.value
        val item = currentState.allScheduleItems.find { it.id == itemId } ?: return

        Log.d(TAG, "moveItemToDay: moveItemToDay - itemId: $itemId, from day: ${item.dayIndex}, to day: $targetDayIndex")

        // allScheduleItems에서 해당 아이템을 대상 day로 이동하고 sequence 재정렬 (단일 소스 업데이트)
        val updatedAllItems = currentState.allScheduleItems.map { existingItem ->
            if (existingItem.id == itemId) {
                // 이동할 아이템의 dayIndex 변경
                existingItem.copy(dayIndex = targetDayIndex)
            } else {
                existingItem
            }
        }

        // 각 day별로 sequence 재정렬
        val resequencedAllItems = updatedAllItems.groupBy { it.dayIndex }.flatMap { (_, items) ->
            items.mapIndexed { index, item ->
                item.copy(sequence = index + 1)
            }
        }

        // 파생 데이터 생성
        val updatedScheduleItemsByDay = resequencedAllItems.groupBy { it.dayIndex }
        val updatedCurrentDayItems = updatedScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

        // 현재 날짜의 마커와 경로 업데이트
        val updatedMarkers = createMarkersFromScheduleItems(updatedCurrentDayItems)
        val updatedRoutes = createRoutesFromMarkers(updatedMarkers)

        _uiState.update { it.copy(
            allScheduleItems = resequencedAllItems, // 단일 소스 업데이트
            scheduleItems = updatedCurrentDayItems, // 파생 데이터
            scheduleItemsByDay = updatedScheduleItemsByDay, // 파생 데이터
            markers = updatedMarkers,
            routes = updatedRoutes,
            selectedItemForAdjust = null // 이동 후 선택 해제
        ) }
    }

    // 편집 모드 관련 함수들
    fun toggleEditMode() {
        val currentState = _uiState.value
        _uiState.update { it.copy(
            isEditMode = !it.isEditMode,
            selectedItemsForEdit = emptySet()
        ) }
    }

    fun completeEditMode(scheduleId: String) {
        val currentState = _uiState.value
        val currentDayIndex = currentState.currentDayIndex

        Log.d(TAG, "completeEditMode: 편집 완료 - 스케줄 다시 로드 (현재 Day: $currentDayIndex 유지)")
        _uiState.update { it.copy(
            isEditMode = false,
            selectedItemsForEdit = emptySet()
        ) }
        // 현재 day를 유지하면서 서버에서 최신 데이터 다시 불러오기
        reloadScheduleDetail(scheduleId, currentDayIndex)
    }

    fun toggleItemSelection(itemId: String) {
        val currentState = _uiState.value
        val updatedSelection = if (currentState.selectedItemsForEdit.contains(itemId)) {
            currentState.selectedItemsForEdit - itemId
        } else {
            currentState.selectedItemsForEdit + itemId
        }
        _uiState.update { it.copy(selectedItemsForEdit = updatedSelection) }
    }

    fun deleteSelectedItems() {
        val currentState = _uiState.value
        val selectedIds = currentState.selectedItemsForEdit

        Log.d(TAG, "deleteSelectedItems: deleteSelectedItems - selectedIds: $selectedIds")

        // allScheduleItems에서 선택된 아이템들 제거 (단일 소스 업데이트)
        val updatedAllItems = currentState.allScheduleItems.filterNot { selectedIds.contains(it.id) }

        // 각 day별로 sequence 재정렬
        val resequencedAllItems = updatedAllItems.groupBy { it.dayIndex }.flatMap { (_, items) ->
            items.mapIndexed { index, item ->
                item.copy(sequence = index + 1)
            }
        }

        // 파생 데이터 생성
        val updatedScheduleItemsByDay = resequencedAllItems.groupBy { it.dayIndex }
        val updatedCurrentDayItems = updatedScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

        // 마커와 경로도 업데이트
        val updatedMarkers = createMarkersFromScheduleItems(updatedCurrentDayItems)
        val updatedRoutes = createRoutesFromMarkers(updatedMarkers)

        _uiState.update { it.copy(
            allScheduleItems = resequencedAllItems, // 단일 소스 업데이트
            scheduleItems = updatedCurrentDayItems, // 파생 데이터
            scheduleItemsByDay = updatedScheduleItemsByDay, // 파생 데이터
            markers = updatedMarkers,
            routes = updatedRoutes,
            selectedItemsForEdit = emptySet()
        ) }
    }

    /**
     * 플랜 카드 삭제
     */
    fun deleteSingleItem(itemId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value

            Log.d(TAG, "deleteSingleItem: === 플랜 삭제 시작 ===")
            Log.d(TAG, "deleteSingleItem: 삭제할 플랜 ID: $itemId")

            try {
                // 서버에서 플랜 삭제 API 호출
                val planId = itemId.toLongOrNull()
                if (planId != null) {
                    Log.d(TAG, "deleteSingleItem: 서버 API 호출 - planId: $planId")
                    val result = deletePlanUseCase(planId)

                    result.fold(
                        onSuccess = {
                            Log.d(TAG, "deleteSingleItem: 서버에서 플랜 삭제 성공")

                            // UI에서 아이템 제거
                            val updatedAllItems = currentState.allScheduleItems.filterNot { it.id == itemId }

                            // 각 day별로 sequence 재정렬
                            val resequencedAllItems = updatedAllItems.groupBy { it.dayIndex }.flatMap { (_, items) ->
                                items.mapIndexed { index, item ->
                                    item.copy(sequence = index + 1)
                                }
                            }

                            // 파생 데이터 생성
                            val updatedScheduleItemsByDay = resequencedAllItems.groupBy { it.dayIndex }
                            val updatedCurrentDayItems = updatedScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()

                            // 마커와 경로도 업데이트
                            val updatedMarkers = createMarkersFromScheduleItems(updatedCurrentDayItems)
                            val updatedRoutes = createRoutesFromMarkers(updatedMarkers)

                            _uiState.update { it.copy(
                                allScheduleItems = resequencedAllItems, // 단일 소스 업데이트
                                scheduleItems = updatedCurrentDayItems, // 파생 데이터
                                scheduleItemsByDay = updatedScheduleItemsByDay, // 파생 데이터
                                markers = updatedMarkers,
                                routes = updatedRoutes,
                                selectedMarker = null, // 선택된 마커도 초기화
                                shouldMaintainZoom = false
                            ) }
                        },
                        onFailure = { error ->
                            Log.e(TAG, "deleteSingleItem: 서버에서 플랜 삭제 실패: ${error.message}")
                            _uiState.update { it.copy(errorMessage = "플랜 삭제에 실패했습니다: ${error.message}") }
                        }
                    )
                } else {
                    Log.e(TAG, "deleteSingleItem: 잘못된 플랜 ID: $itemId")
                    _uiState.update { it.copy(errorMessage = "잘못된 플랜 ID입니다") }
                }
            } catch (e: Exception) {
                Log.e(TAG, "deleteSingleItem: 플랜 삭제 중 예외 발생: ${e.message}")
                _uiState.update { it.copy(errorMessage = "플랜 삭제 중 오류가 발생했습니다: ${e.message}") }
            }

            Log.d(TAG, "deleteSingleItem: === 플랜 삭제 완료 ===")
        }
    }

    fun moveItem(fromIndex: Int, toIndex: Int) {
        val currentState = _uiState.value
        val currentDayItems = currentState.scheduleItems.toMutableList()

        Log.d(TAG, "moveItem: moveItem - fromIndex: $fromIndex, toIndex: $toIndex")

        if (fromIndex in currentDayItems.indices && toIndex in currentDayItems.indices) {
            val item = currentDayItems.removeAt(fromIndex)
            currentDayItems.add(toIndex, item)

            // 현재 day의 순서 번호 재정렬
            val reorderedCurrentDayItems = currentDayItems.mapIndexed { index, item ->
                item.copy(sequence = index + 1)
            }

            // allScheduleItems에서 현재 day의 아이템들을 업데이트 (단일 소스 업데이트)
            val updatedAllItems = currentState.allScheduleItems.map { existingItem ->
                if (existingItem.dayIndex == currentState.currentDayIndex) {
                    // 현재 day의 아이템은 재정렬된 것으로 교체
                    reorderedCurrentDayItems.find { it.id == existingItem.id } ?: existingItem
                } else {
                    // 다른 day의 아이템은 그대로 유지
                    existingItem
                }
            }

            // 파생 데이터 생성
            val updatedScheduleItemsByDay = updatedAllItems.groupBy { it.dayIndex }

            // 마커와 경로도 업데이트
            val updatedMarkers = createMarkersFromScheduleItems(reorderedCurrentDayItems)
            val updatedRoutes = createRoutesFromMarkers(updatedMarkers)

            // API 호출 - plan sequence 업데이트
            viewModelScope.launch {
                try {
                    val movedItem = reorderedCurrentDayItems[toIndex]
                    val anchorItem: ScheduleDetailItem?
                    val direction: String

                    if (toIndex > fromIndex) {
                        // 뒤로 이동 - 목표 위치 뒤에 있는 아이템이 기준점
                        anchorItem = if (toIndex < reorderedCurrentDayItems.size-1) {
                            reorderedCurrentDayItems[toIndex + 1]
                        } else {
                            reorderedCurrentDayItems[toIndex - 1]
                        }
                        direction = if (toIndex < reorderedCurrentDayItems.size - 1) "PREV" else "NEXT"
                    } else {
                        // 앞으로 이동 - 목표 위치에 있는 다음 아이템이 기준점
                        anchorItem = if (toIndex < reorderedCurrentDayItems.size - 1) {
                            reorderedCurrentDayItems[toIndex + 1]
                        } else if (toIndex > 0) {
                            reorderedCurrentDayItems[toIndex - 1]
                        } else {
                            null
                        }
                        direction = if (toIndex < reorderedCurrentDayItems.size - 1) "PREV" else "NEXT"
                    }

                    reorderedCurrentDayItems.forEachIndexed { index, item ->
                        Log.d(TAG, "moveItem API 호출: [${index + 1}] ${item.title} (ID: ${item.id})")
                    }

                    if (anchorItem != null) {
                        val planSequenceUpdate = PlanSequenceUpdate(
                            planId = movedItem.id.toLongOrNull() ?: 0L,
                            anchorPlanId = anchorItem.id.toLongOrNull() ?: 0L,
                            direction = direction
                        )

                        val result = updatePlanSequenceUseCase(planSequenceUpdate)
                        result.onSuccess {
                            Log.d(TAG, "moveItem API 호출: 서버 순서 변경 성공!")
                        }
                        result.onFailure { error ->
                            Log.e(TAG, "moveItem API 호출: 서버 순서 변경 실패: ${error.message}")
                            // API 실패 시 에러 처리 (UI는 이미 업데이트됨)
                            _uiState.update { it.copy(errorMessage = "순서 변경에 실패했습니다: ${error.message}") }
                        }
                    } else {
                        Log.w(TAG, "moveItem API 호출: 기준 아이템이 없어서 API 호출하지 않음 (단일 아이템이거나 오류)")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "moveItem API 호출: 예외 발생: ${e.message}")
                    _uiState.update { it.copy(errorMessage = "순서 변경 중 오류가 발생했습니다: ${e.message}") }
                }
            }

            _uiState.update { it.copy(
                allScheduleItems = updatedAllItems, // 단일 소스 업데이트
                scheduleItems = reorderedCurrentDayItems, // 파생 데이터
                scheduleItemsByDay = updatedScheduleItemsByDay, // 파생 데이터
                markers = updatedMarkers,
                routes = updatedRoutes
            ) }
        }
    }
}