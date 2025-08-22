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
import com.codemon.sulrail.domain.usecase.schedule.GetScheduleDetailUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetAiScheduleDetailUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdatePlanSequenceUseCase
import com.codemon.sulrail.domain.usecase.schedule.DeletePlanUseCase
import com.codemon.sulrail.domain.usecase.schedule.CreatePlacePlanUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdatePlacePlanUseCase
import com.codemon.sulrail.domain.usecase.schedule.RecreateAiScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.ConfirmAiScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetScheduleGuestUseCase
import com.codemon.sulrail.domain.entity.schedule.plan.PlanSequenceUpdate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanUpdate
import com.codemon.sulrail.presentation.mapper.ScheduleDetailUiMapper
import com.codemon.sulrail.domain.entity.place.PlaceCardDetail
import com.codemon.sulrail.domain.entity.schedule.ScheduleGuest
import com.codemon.sulrail.domain.entity.mate.MateGuest
import com.codemon.sulrail.presentation.model.DayInfo
import com.codemon.sulrail.presentation.model.ScheduleDetailItem
import com.codemon.sulrail.presentation.model.ScheduleDetailUiState
import com.codemon.sulrail.presentation.model.ScheduleItemType
import com.codemon.sulrail.presentation.model.ScheduleTab

private const val TAG = "ScheduleDetailViewModel"
@HiltViewModel
class ScheduleDetailViewModel @Inject constructor(
    private val getScheduleDetailUseCase: GetScheduleDetailUseCase,
    private val getAiScheduleDetailUseCase: GetAiScheduleDetailUseCase,
    private val updatePlanSequenceUseCase: UpdatePlanSequenceUseCase,
    private val deletePlanUseCase: DeletePlanUseCase,
    private val createPlacePlanUseCase: CreatePlacePlanUseCase,
    private val updatePlacePlanUseCase: UpdatePlacePlanUseCase,
    private val recreateAiScheduleUseCase: RecreateAiScheduleUseCase,
    private val confirmAiScheduleUseCase: ConfirmAiScheduleUseCase,
    private val getScheduleGuestUseCase: GetScheduleGuestUseCase
    // 나중에 의존성 주입으로 변경 예정: private val uiMapper: ScheduleDetailUiMapper
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleDetailUiState())
    val uiState: StateFlow<ScheduleDetailUiState> = _uiState.asStateFlow()

    // ===================================================================================================
    // 1. 데이터 로딩 및 초기화 관련 함수들
    // ===================================================================================================
    
    /**
     * 스케줄 상세 정보를 로딩하여 UI 상태 업데이트
     * @param scheduleId 로딩할 스케줄 ID (AI 모드에서는 aiCreatedId)
     * @param isFromAi AI 생성 스케줄인지 여부
     */
    fun loadScheduleDetail(scheduleId: String, isFromAi: Boolean = false) {
        viewModelScope.launch {
            val currentState = _uiState.value
            
            // 이미 로딩 중이면 중복 요청 방지
            if (currentState.isLoading) {
                Log.d(TAG, "loadScheduleDetail: 이미 로딩 중이므로 중복 요청 방지")
                return@launch
            }
            
            // 로딩 상태만 업데이트 - 데이터 초기화는 하지 않음 (무한 로딩 방지)
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = if (isFromAi) {
                    // AI 생성 스케줄 조회
                    getAiScheduleDetailUseCase(scheduleId)
                } else {
                    // 일반 스케줄 조회
                    getScheduleDetailUseCase(scheduleId.toLongOrNull() ?: 0L)
                }
                result.fold(
                    onSuccess = { schedule ->
                        Log.d(TAG, "loadScheduleDetail: Successfully loaded schedule: ${schedule.title}")
                        Log.d(TAG, "loadScheduleDetail: Schedule ID: ${schedule.scheduleId}, isFromAi: $isFromAi")
                        convertScheduleToItems(schedule)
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
     * AI 스케줄 재생성 요청
     * 현재 aiCreatedId를 바탕으로 AI 재생성 API를 호출하고 새로운 aiCreatedId를 받아 화면 갱신
     */
    fun recreateAiSchedule(currentAiCreatedId: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "recreateAiSchedule: AI 스케줄 재생성 시작")
                _uiState.update { it.copy(isAiRecreating = true, isLoading = false) }

                Log.d(TAG, "recreateAiSchedule: API 호출 - aiCreatedId: $currentAiCreatedId")

                val result = recreateAiScheduleUseCase(currentAiCreatedId)
                
                result.fold(
                    onSuccess = { newAiCreatedId ->
                        Log.d(TAG, "recreateAiSchedule: 재생성 성공 - newAiCreatedId: $newAiCreatedId")
                        
                        // AI 재생성 완료했지만 isAiRecreating을 유지하여 연속적인 LoadingAi 표시
                        _uiState.update { it.copy(
                            schedule = null,
                            scheduleItems = emptyList(),
                            allScheduleItems = emptyList(),
                            scheduleItemsByDay = emptyMap(),
                            markers = emptyList(),
                            routes = emptyList(),
                            selectedMarker = null,
                            currentDayIndex = 0,
                            errorMessage = null
                        ) }
                        
                        // 새로운 AI 스케줄 데이터 로드 (내부적으로 isAiRecreating을 false로 변경)
                        loadScheduleDetailForRecreation(newAiCreatedId)
                    },
                    onFailure = { error ->
                        Log.e(TAG, "recreateAiSchedule: 재생성 실패: ${error.message}")
                        _uiState.update { it.copy(
                            isAiRecreating = false,
                            isLoading = false,
                            errorMessage = "AI 스케줄 재생성에 실패했습니다: ${error.message}"
                        ) }
                    }
                )

            } catch (e: Exception) {
                Log.e(TAG, "recreateAiSchedule: 예외 발생: ${e.message}")
                _uiState.update { it.copy(
                    isAiRecreating = false,
                    isLoading = false,
                    errorMessage = "AI 스케줄 재생성 중 오류가 발생했습니다: ${e.message}"
                ) }
            }
        }
    }

    /**
     * AI 재생성 후 새로운 스케줄 데이터를 로딩 (isAiRecreating 상태를 마지막에 false로 변경)
     * @param scheduleId 로딩할 AI 스케줄 ID
     */
    private fun loadScheduleDetailForRecreation(scheduleId: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "loadScheduleDetailForRecreation: AI 재생성 후 데이터 로딩 시작")

                val result = getAiScheduleDetailUseCase(scheduleId)
                
                result.fold(
                    onSuccess = { schedule ->
                        Log.d(TAG, "loadScheduleDetailForRecreation: Successfully loaded schedule: ${schedule.title}")
                        convertScheduleToItems(schedule)
                        
                        // 데이터 로딩 완료 후에만 isAiRecreating을 false로 변경
                        _uiState.update { it.copy(
                            isAiRecreating = false,
                            isLoading = false,
                            schedule = schedule,
                            scheduleTitle = schedule.title,
                            startDate = schedule.startDate.toString().replace("-", "."),
                            endDate = schedule.endDate.toString().replace("-", "."),
                            totalDays = try {
                                ScheduleDetailUiMapper.calculateTotalDays(schedule.startDate, schedule.endDate)
                            } catch (e: Exception) {
                                1
                            }
                        ) }
                    },
                    onFailure = { error ->
                        Log.d(TAG, "loadScheduleDetailForRecreation: Failed to load schedule: ${error.message}")
                        _uiState.update { it.copy(
                            isAiRecreating = false,
                            isLoading = false,
                            errorMessage = "일정을 불러오는 데 실패했습니다: ${error.message}"
                        ) }
                    }
                )

            } catch (e: Exception) {
                Log.d(TAG, "loadScheduleDetailForRecreation: Exception loading schedule: ${e.message}")
                _uiState.update { it.copy(
                    isAiRecreating = false,
                    isLoading = false,
                    errorMessage = e.message
                ) }
            }
        }
    }

    /**
     * 플랜 순서 변경 후 스케줄을 다시 로딩하면서 현재 선택된 날짜 인덱스를 유지
     * @param scheduleId 리로드할 스케줄 ID
     * @param maintainDayIndex 유지할 현재 날짜 인덱스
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
                                ScheduleDetailUiMapper.calculateTotalDays(schedule.startDate, schedule.endDate)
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
     * Navigation에서 보존된 스케줄 데이터를 복원하여 UI 상태 업데이트
     * @param preservedItems 보존된 스케줄 아이템 리스트
     */
    fun restoreScheduleData(preservedItems: List<ScheduleDetailItem>) {
        val currentState = _uiState.value
        
        // 편집 모드일 때는 데이터 복원하지 않음 (드래그 앤 드롭 상태 보존)
        if (currentState.isEditMode) {
            Log.d(TAG, "restoreScheduleData: 편집 모드 중이므로 데이터 복원 생략")
            return
        }
        
        // 로딩 중일 때는 데이터 복원하지 않음 (재생성 중인 경우)
        if (currentState.isLoading) {
            Log.d(TAG, "restoreScheduleData: 로딩 중이므로 데이터 복원 생략")
            return
        }
        
        // AI 모드일 때는 preserved data 보다 새로운 데이터 우선
        if (currentState.isFromAiRecommendation) {
            Log.d(TAG, "restoreScheduleData: AI 모드 중이므로 데이터 복원 생략")
            return
        }
        
        Log.d(TAG, "restoreScheduleData: Restoring ${preservedItems.size} preserved items")
        
        // 일관된 데이터 업데이트 메서드 사용
        updateScheduleItemsConsistently { preservedItems }
        
        _uiState.update { it.copy(
            isLoading = false,
            errorMessage = null
        ) }
    }

    // ===================================================================================================
    // 2. 데이터 변환 및 매핑 관련 함수들r
    // ===================================================================================================
    
    /**
     * 모든 스케줄 아이템 데이터를 일관성 있게 업데이트
     * 단일 소스를 기준으로 모든 파생 데이터 생성
     * @param updater allScheduleItems를 변경하는 함수
     */
    private fun updateScheduleItemsConsistently(updater: (List<ScheduleDetailItem>) -> List<ScheduleDetailItem>) {
        val currentState = _uiState.value
        val updatedAllItems = updater(currentState.allScheduleItems)
        
        // 단일 소스에서 모든 파생 데이터 생성 (API에서 받은 index를 그대로 사용)
        val updatedScheduleItemsByDay = updatedAllItems.groupBy { it.dayIndex }
        val updatedCurrentDayItems = updatedScheduleItemsByDay[currentState.currentDayIndex] ?: emptyList()
        val updatedMarkers = createMarkersFromScheduleItems(updatedCurrentDayItems)
        val updatedRoutes = createRoutesFromMarkers(updatedMarkers)
        
        _uiState.update { 
            it.copy(
                allScheduleItems = updatedAllItems,
                scheduleItemsByDay = updatedScheduleItemsByDay,
                scheduleItems = updatedCurrentDayItems,
                markers = updatedMarkers,
                routes = updatedRoutes
            )
        }
    }
    
    /**
     * Schedule 엔티티를 UI용 ScheduleDetailItem 리스트로 변환하고 UI 상태 업데이트
     * UiMapper를 사용하여 도메인 엔티티를 프레젠테이션 모델로 변환
     * @param schedule 변환할 Schedule 엔티티
     * @param maintainDayIndex 유지할 현재 날짜 인덱스 (기본값: 0)
     */
    private fun convertScheduleToItems(schedule: Schedule, maintainDayIndex: Int = 0) {
        // Mapper를 통해 데이터 변환
        val scheduleItems = ScheduleDetailUiMapper.mapScheduleToItems(schedule)

        // UI 상태 업데이트 - 날짜별로 그룹화 (API에서 받은 index를 그대로 사용)
        val scheduleItemsByDay = scheduleItems.groupBy { it.dayIndex }
        val currentDayItems = scheduleItemsByDay[maintainDayIndex] ?: emptyList()
        val markers = createMarkersFromScheduleItems(currentDayItems)
        val routes = createRoutesFromMarkers(markers)

        // 빈 상태일 때 서울 중심을 보여주는 지도 상태 설정
        val defaultMapState = if (markers.isEmpty()) {
            MapState(
                showMarkers = true,
                showRoutes = true,
                selectedMarkerId = null,
                markerTypeFilter = null,
                cameraPosition = CameraPosition.fromLatLngZoom(
                    LatLng(36.5, 127.5), // 남한 전체 보기 좌표
                    6f // 더 넓은 지역이 보이도록 줄임 레벨 조정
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
     * 스케줄 아이템들로부터 지도에 표시할 마커들을 생성
     * 위도/경도 정보가 있는 아이템들만 마커로 변환
     * @param items 마커로 변환할 스케줄 아이템 리스트
     * @return 생성된 TravelMarker 리스트
     */
    
    /**
     * 현재 탭에 따라 지도 마커를 업데이트
     */
    private fun updateMapMarkersForCurrentTab(tab: ScheduleTab, currentState: ScheduleDetailUiState) {
        val itemsToShow = when (tab) {
            ScheduleTab.MY_TRAVEL -> currentState.scheduleItems
            ScheduleTab.COMPANION -> currentState.companionItems.filter { it.type != ScheduleItemType.COMPANION_HEADER }
        }
        
        val updatedMarkers = createMarkersFromScheduleItems(itemsToShow)
        val updatedRoutes = createRoutesFromMarkers(updatedMarkers)
        
        _uiState.update { it.copy(
            markers = updatedMarkers,
            routes = updatedRoutes,
            selectedMarker = null // 탭 변경 시 선택된 마커 해제
        ) }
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
                        ScheduleItemType.ACCOMMODATION -> MarkerType.ACCOMMODATION
                        else -> MarkerType.CUSTOM
                    },
                    number = index + 1, // 각 날짜별로 1부터 시작
                    isSelected = _uiState.value.selectedMarker?.id == item.id
                )
            } else null
        }
    }

    /**
     * 마커들 간의 이동 경로를 생성하여 지도에 선으로 표시
     * 순서대로 연결된 마커들 사이에 TravelRoute를 생성
     * @param markers 경로를 생성할 마커 리스트
     * @return 생성된 TravelRoute 리스트
     */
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
                    width = if (nextMarker.type == MarkerType.TRAIN) 8f else 7f
                )
            )
        }

        return routes
    }

    // ===================================================================================================
    // 3. 지도 관련 기능 함수들
    // ===================================================================================================
    
    /**
     * 특정 마커를 선택하고 카메라를 해당 위치로 이동
     * @param markerId 선택할 마커의 ID
     * @param cameraPositionState 카메라 위치 상태 (옵션)
     */
    fun selectMarker(markerId: Long, cameraPositionState: CameraPositionState? = null) {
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

    /**
     * 지도 상태 업데이트 (줌 레벨, 카메라 위치 등)
     * @param newMapState 새로운 지도 상태
     */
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

    /**
     * 지도 클릭 시 처리 (마커 선택 해제)
     * @param latLng 클릭된 위치의 좌표
     */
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

    /**
     * 지도 확장/축소 토글
     */
    fun toggleMapExpanded() {
        _uiState.update { it.copy(
            isMapExpanded = !it.isMapExpanded
        ) }
    }

    // ===================================================================================================
    // 4. 날짜/일차 관리 관련 함수들
    // ===================================================================================================
    
    /**
     * 특정 날짜(일차)를 선택하여 해당 날짜의 스케줄 아이템들을 표시
     * @param dayIndex 선택할 날짜 인덱스 (0부터 시작)
     */
    fun selectDay(dayIndex: Int) {
        if (dayIndex in 0 until _uiState.value.totalDays) {
            val currentState = _uiState.value
            // allScheduleItems에서 해당 day의 아이템들 필터링
            val dayItems = currentState.allScheduleItems.filter { it.dayIndex == dayIndex }
            val markers = createMarkersFromScheduleItems(dayItems)
            val routes = createRoutesFromMarkers(markers)

            // scheduleItemsByDay도 최신 상태로 업데이트
            val updatedItemsByDay = currentState.allScheduleItems.groupBy { it.dayIndex }

            // 빈 페이지일 때 서울 중심 보기로 지도 상태 설정
            val mapState = if (markers.isEmpty()) {
                MapState(
                    showMarkers = true,
                    showRoutes = true,
                    selectedMarkerId = null,
                    markerTypeFilter = null,
                    cameraPosition = CameraPosition.fromLatLngZoom(
                        LatLng(36.5, 127.5), // 남한 전체 보기 좌표
                        6f // 더 넓은 지역이 보이도록 줄임 레벨 조정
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

            // 날짜 변경 시 동행 데이터 새로고침
            refreshCompanionDataOnDayChange()
        }
    }

    /**
     * 스케줄의 모든 날짜 정보를 DayInfo 리스트로 반환
     * UI에서 날짜 선택기나 탭에 사용
     * @return 날짜 정보가 담긴 DayInfo 리스트
     */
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

    // ===================================================================================================
    // 5. 아이템 상태 관리 관련 함수들
    // ===================================================================================================
    
    /**
     * 스케줄 아이템의 완료 상태를 토글
     * @param itemId 상태를 변경할 아이템 ID
     */
    fun toggleItemCompletion(itemId: Long) {
        Log.d(TAG, "toggleItemCompletion: toggleItemCompletion - itemId: $itemId")
        
        updateScheduleItemsConsistently { items ->
            items.map { item ->
                if (item.id == itemId) {
                    item.copy(isCompleted = !item.isCompleted)
                } else item
            }
        }
    }

    /**
     * 에러 메시지를 클리어하여 UI에서 에러 상태 제거
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // ===================================================================================================
    // 6. 장소 추가 및 시간 업데이트 관련 함수들
    // ===================================================================================================
    
    /**
     * PlaceSearch에서 선택된 장소를 현재 스케줄에 추가
     * @param place 추가할 장소 정보
     * @param targetDayIndex 추가할 목표 날짜 인덱스 (-1이면 현재 날짜)
     */
    fun addSelectedPlace(place: PlaceCardDetail, targetDayIndex: Int = -1) {
        viewModelScope.launch {
            try {
                val currentState = _uiState.value
                val selectedDayIndex = if (targetDayIndex >= 0) targetDayIndex else currentState.currentDayIndex

                Log.d(TAG, "addSelectedPlace: ============= API 호출 시작 =============")
                Log.d(TAG, "addSelectedPlace: 장소 추가 - ${place.placeDetail.name} (placeId: ${place.placeDetail.placeId})")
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

                Log.d(TAG, "addSelectedPlace: API 파라미터 - scheduleId: $scheduleId, placeId: ${place.placeDetail.placeId}, date: $targetDate")

                // PlacePlanCreate 객체 생성
                val placePlanCreate = PlacePlanCreate(
                    scheduleId = scheduleId,
                    placeId = place.placeDetail.placeId,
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
     * 장소 계획의 방문 시간을 업데이트하고 서버에 반영
     * @param planId 업데이트할 계획 ID
     * @param newTimeString 새로운 시간 문자열 (HH:mm 형식)
     */
    fun updatePlacePlanTime(planId: Long, newTimeString: String) {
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
                    planId = planId,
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

    // ===================================================================================================
    // 7. 모드 관리 (AI, 편집, 일정조정) 관련 함수들
    // ===================================================================================================
    
    /**
     * AI 추천에서 온 스케줄인지 설정
     * @param isFromAi AI 추천 여부
     */
    fun setFromAiRecommendation(isFromAi: Boolean) {
        _uiState.update { currentState ->
            // 모드 변경 시 충돌하는 상태 초기화
            currentState.copy(
                isFromAiRecommendation = isFromAi,
                isAiSelectionMode = isFromAi,
                // AI 모드로 변경 시 편집 상태 초기화
                isEditMode = if (isFromAi) false else currentState.isEditMode,
                selectedItemsForEdit = if (isFromAi) emptySet() else currentState.selectedItemsForEdit,
                isScheduleAdjustMode = if (isFromAi) false else currentState.isScheduleAdjustMode,
                selectedItemForAdjust = if (isFromAi) null else currentState.selectedItemForAdjust,
                showAddScheduleMenu = if (isFromAi) false else currentState.showAddScheduleMenu
            )
        }
    }

    /**
     * ScheduleMain에서 온 스케줄인지 설정
     * @param isFromMain ScheduleMain에서 온 여부
     */
    fun setFromScheduleMain(isFromMain: Boolean) {
        _uiState.update { it.copy(
            isFromScheduleMain = isFromMain
        ) }
    }

    /**
     * AI 추천 선택 확정 처리
     * confirmAiSchedule API를 호출하여 AI 생성 스케줄을 확정하고 일반 모드로 전환
     * @param aiCreatedId 확정할 AI 생성 스케줄의 ID
     */
    fun onAiSelectionConfirmed(aiCreatedId: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "onAiSelectionConfirmed: AI 스케줄 확정 시작")
                _uiState.update { it.copy(isLoading = true) }

                Log.d(TAG, "onAiSelectionConfirmed: API 호출 - aiCreatedId: $aiCreatedId")

                val result = confirmAiScheduleUseCase(aiCreatedId)
                
                result.fold(
                    onSuccess = { scheduleId ->
                        Log.d(TAG, "onAiSelectionConfirmed: AI 스케줄 확정 성공 - scheduleId: $scheduleId")
                        
                        // 로딩 상태 초기화 후 새로운 스케줄 로딩
                        _uiState.update { it.copy(
                            isLoading = false,
                            isAiSelectionMode = false,
                            isFromAiRecommendation = false // 이제 확정된 일반 스케줄
                        ) }
                        
                        // 확정된 일반 스케줄로 리로딩
                        loadScheduleDetail(scheduleId.toString(), isFromAi = false)
                    },
                    onFailure = { error ->
                        Log.e(TAG, "onAiSelectionConfirmed: AI 스케줄 확정 실패: ${error.message}")
                        _uiState.update { it.copy(
                            isLoading = false,
                            errorMessage = "AI 스케줄 확정에 실패했습니다: ${error.message}"
                        ) }
                    }
                )

            } catch (e: Exception) {
                Log.e(TAG, "onAiSelectionConfirmed: 예외 발생: ${e.message}")
                _uiState.update { it.copy(
                    isLoading = false,
                    errorMessage = "AI 스케줄 확정 중 오류가 발생했습니다: ${e.message}"
                ) }
            }
        }
    }

    /**
     * 일정 조정 모드 관련
     */
    /**
     * 스케줄 조정 모드 토글
     */
    fun toggleScheduleAdjustMode() {
        _uiState.update { it.copy(
            isScheduleAdjustMode = !it.isScheduleAdjustMode,
            selectedItemsForEdit = emptySet(),
            selectedItemForAdjust = null
        ) }
    }

    // 편집 모드 관련 함수들
    /**
     * 편집 모드 토글
     */
    fun toggleEditMode() {
        val currentState = _uiState.value
        _uiState.update { it.copy(
            isEditMode = !it.isEditMode,
            selectedItemsForEdit = emptySet()
        ) }
    }

    /**
     * 편집 모드 완료 및 서버에 변경사항 반영
     */
    fun completeEditMode() {
        val currentState = _uiState.value
        val currentDayIndex = currentState.currentDayIndex
        val scheduleId = currentState.schedule?.scheduleId

        Log.d(TAG, "completeEditMode: 편집 완료 - 순서 변경은 드래그 앤 드롭 시 이미 서버에 반영됨")
        Log.d(TAG, "completeEditMode: 현재 scheduleId: $scheduleId")

        // UI 모드 변경 및 선택 상태 초기화
        _uiState.update { it.copy(
            isEditMode = false,
            selectedItemsForEdit = emptySet()
        ) }

        // 편집 모드 종료 후 즉시 현재 상태를 보존 (데이터 손실 방지)
        // 이제 isEditMode가 false이므로 LaunchedEffect에서 onDataPreserved가 호출됨

        // 서버 상태와 동기화를 위한 스케줄 새로고침
        if (scheduleId != null) {
            viewModelScope.launch {
                try {
                    Log.d(TAG, "completeEditMode: 서버에서 최신 데이터 불러오기 - scheduleId: $scheduleId")
                    reloadScheduleDetail(scheduleId.toString(), currentDayIndex)
                } catch (e: Exception) {
                    Log.e(TAG, "completeEditMode: 데이터 새로고침 중 예외 발생 - ${e.message}")
                    _uiState.update { it.copy(errorMessage = "데이터 새로고침 중 오류가 발생했습니다") }
                }
            }
        } else {
            Log.e(TAG, "completeEditMode: scheduleId가 null입니다")
            _uiState.update { it.copy(errorMessage = "스케줄 ID를 찾을 수 없습니다") }
        }
    }

    // ===================================================================================================
    // 8. 아이템 선택 및 삭제 관련 함수들
    // ===================================================================================================
    
    /**
     * 편집 모드에서 아이템 선택/선택해제 토글
     * @param itemId 선택할 아이템 ID
     */
    fun toggleItemSelection(itemId: Long) {
        val currentState = _uiState.value
        val updatedSelection = if (currentState.selectedItemsForEdit.contains(itemId)) {
            currentState.selectedItemsForEdit - itemId
        } else {
            currentState.selectedItemsForEdit + itemId
        }
        _uiState.update { it.copy(selectedItemsForEdit = updatedSelection) }
    }

    /**
     * 선택된 아이템들을 일괄 삭제
     */
    fun deleteSelectedItems() {
        viewModelScope.launch {
            val currentState = _uiState.value
            val selectedIds = currentState.selectedItemsForEdit

            Log.d(TAG, "deleteSelectedItems: 일괄 삭제 시작 - selectedIds: $selectedIds")

            if (selectedIds.isEmpty()) {
                Log.d(TAG, "deleteSelectedItems: 선택된 아이템이 없음")
                return@launch
            }

            try {
                // 로딩 상태 시작
                _uiState.update { it.copy(isLoading = true) }

                // 선택된 각 아이템을 개별적으로 삭제
                for (itemId in selectedIds) {
                    Log.d(TAG, "deleteSelectedItems: 아이템 삭제 중 - itemId: $itemId")
                    
                    val result = deletePlanUseCase(itemId)
                    
                    result.fold(
                        onSuccess = {
                            Log.d(TAG, "deleteSelectedItems: 아이템 삭제 성공 - itemId: $itemId")
                        },
                        onFailure = { error ->
                            Log.e(TAG, "deleteSelectedItems: 아이템 삭제 실패 - itemId: $itemId, error: ${error.message}")
                            _uiState.update { 
                                it.copy(
                                    isLoading = false,
                                    errorMessage = "아이템 삭제에 실패했습니다: ${error.message}"
                                )
                            }
                            return@launch
                        }
                    )
                }

                Log.d(TAG, "deleteSelectedItems: 모든 아이템 삭제 완료")

                // UI에서 선택된 아이템들 제거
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
                    isLoading = false,
                    allScheduleItems = resequencedAllItems,
                    scheduleItems = updatedCurrentDayItems,
                    scheduleItemsByDay = updatedScheduleItemsByDay,
                    markers = updatedMarkers,
                    routes = updatedRoutes,
                    selectedItemsForEdit = emptySet()
                ) }

                Log.d(TAG, "deleteSelectedItems: UI 업데이트 완료")

            } catch (e: Exception) {
                Log.e(TAG, "deleteSelectedItems: 예외 발생: ${e.message}")
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = "아이템 삭제 중 오류가 발생했습니다: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * 플랜 카드 삭제
     */
    /**
     * 단일 아이템 삭제
     * @param itemId 삭제할 아이템 ID
     */
    fun deleteSingleItem(itemId: Long) {
        viewModelScope.launch {
            val currentState = _uiState.value

            Log.d(TAG, "deleteSingleItem: === 플랜 삭제 시작 ===")
            Log.d(TAG, "deleteSingleItem: 삭제할 플랜 ID: $itemId")

            try {
                // 서버에서 플랜 삭제 API 호출
                val planId = itemId
                if (planId != null) {
                    Log.d(TAG, "deleteSingleItem: 서버 API 호출 - planId: $planId")
                    val result = deletePlanUseCase(planId)

                    result.fold(
                        onSuccess = {
                            Log.d(TAG, "deleteSingleItem: 서버에서 플랜 삭제 성공")

                            // UI에서 아이템 제거
                            val updatedAllItems =
                                currentState.allScheduleItems.filterNot { it.id == itemId }

                            // 각 day별로 sequence 재정렬
                            val resequencedAllItems =
                                updatedAllItems.groupBy { it.dayIndex }.flatMap { (_, items) ->
                                    items.mapIndexed { index, item ->
                                        item.copy(sequence = index + 1)
                                    }
                                }

                            // 파생 데이터 생성
                            val updatedScheduleItemsByDay =
                                resequencedAllItems.groupBy { it.dayIndex }
                            val updatedCurrentDayItems =
                                updatedScheduleItemsByDay[currentState.currentDayIndex]
                                    ?: emptyList()

                            // 마커와 경로도 업데이트
                            val updatedMarkers =
                                createMarkersFromScheduleItems(updatedCurrentDayItems)
                            val updatedRoutes = createRoutesFromMarkers(updatedMarkers)

                            _uiState.update {
                                it.copy(
                                    allScheduleItems = resequencedAllItems, // 단일 소스 업데이트
                                    scheduleItems = updatedCurrentDayItems, // 파생 데이터
                                    scheduleItemsByDay = updatedScheduleItemsByDay, // 파생 데이터
                                    markers = updatedMarkers,
                                    routes = updatedRoutes,
                                    selectedMarker = null, // 선택된 마커도 초기화
                                    shouldMaintainZoom = false
                                )
                            }
                        },
                        onFailure = { error ->
                            Log.e(TAG, "deleteSingleItem: 서버에서 플랜 삭제 실패: ${error.message}")
                            _uiState.update { it.copy(errorMessage = "플랜 삭제에 실패했습니다: ${error.message}") }
                        }
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "deleteSingleItem: 플랜 삭제 중 예외 발생: ${e.message}")
                _uiState.update { it.copy(errorMessage = "플랜 삭제 중 오류가 발생했습니다: ${e.message}") }
            }

            Log.d(TAG, "deleteSingleItem: === 플랜 삭제 완료 ===")
        }
    }

    // ===================================================================================================
    // 9. 아이템 이동 및 순서 변경 관련 함수들
    // ===================================================================================================
    
    /**
     * 같은 날짜 내에서 아이템 순서 변경 (드래그 앤 드롭) - 즉시 서버 반영
     * @param fromIndex 드래그 시작한 원본 위치 인덱스  
     * @param toIndex 드롭한 목표 위치 인덱스
     */
    fun moveItem(fromIndex: Int, toIndex: Int) {
        Log.d(TAG, "=== moveItem 시작 ===")
        Log.d(TAG, "moveItem: 즉시 순서 변경 및 서버 반영 - from=$fromIndex to=$toIndex")
        
        val currentState = _uiState.value
        val items = currentState.scheduleItems.toMutableList()
        
        Log.d(TAG, "moveItem: 현재 편집모드: ${currentState.isEditMode}")
        Log.d(TAG, "moveItem: 현재 아이템 개수: ${items.size}")
        Log.d(TAG, "moveItem: 이동 전 순서: ${items.mapIndexed { i, item -> "$i: ${item.title}" }}")
        Log.d(TAG, "moveItem: 이동 전 UI 순서: ${currentState.scheduleItems.map { "${it.title}(seq:${it.sequence})" }}")

        // 강화된 유효성 검사
        when {
            fromIndex == toIndex -> {
                Log.d(TAG, "moveItem: 이동 없음 (fromIndex == toIndex)")
                return
            }
            items.isEmpty() -> {
                Log.w(TAG, "moveItem: 아이템 리스트가 비어있음")
                return
            }
            fromIndex !in items.indices -> {
                Log.e(TAG, "moveItem: 유효하지 않은 fromIndex=$fromIndex (아이템 개수: ${items.size})")
                return
            }
            toIndex !in items.indices -> {
                Log.e(TAG, "moveItem: 유효하지 않은 toIndex=$toIndex (아이템 개수: ${items.size})")
                return
            }
            fromIndex < 0 || toIndex < 0 -> {
                Log.e(TAG, "moveItem: 음수 인덱스 - fromIndex=$fromIndex, toIndex=$toIndex")
                return
            }
        }

        // 실제 아이템 이동
        val movedItem = items.removeAt(fromIndex)
        items.add(toIndex, movedItem)
        
        Log.d(TAG, "moveItem: 이동 후 순서: ${items.mapIndexed { i, item -> "$i: ${item.title}" }}")

        // 현재 날짜의 아이템들을 새 순서로 업데이트 (sequence도 함께) - 1부터 시작
        val reorderedDayItems = items.mapIndexed { index, item ->
            item.copy(sequence = index + 1)
        }
        
        // allScheduleItems에서 현재 날짜 아이템들을 정확히 교체
        val updatedAllItems = currentState.allScheduleItems.toMutableList()
        
        // 현재 날짜의 아이템들을 새로운 순서로 교체
        reorderedDayItems.forEachIndexed { newIndex, reorderedItem ->
            val allItemsIndex = updatedAllItems.indexOfFirst { it.id == reorderedItem.id }
            if (allItemsIndex != -1) {
                updatedAllItems[allItemsIndex] = reorderedItem
            }
        }
        
        // 파생 데이터 생성
        val updatedScheduleItemsByDay = updatedAllItems.groupBy { it.dayIndex }
        val updatedMarkers = createMarkersFromScheduleItems(reorderedDayItems)
        val updatedRoutes = createRoutesFromMarkers(updatedMarkers)

        // UI 먼저 업데이트
        _uiState.update { state ->
            state.copy(
                allScheduleItems = updatedAllItems,
                scheduleItems = reorderedDayItems,
                scheduleItemsByDay = updatedScheduleItemsByDay,
                markers = updatedMarkers,
                routes = updatedRoutes
            )
        }
        
        Log.d(TAG, "moveItem: UI 업데이트 완료")
        Log.d(TAG, "moveItem: 최종 scheduleItems 순서: ${reorderedDayItems.map { "${it.title}(seq:${it.sequence})" }}")
        Log.d(TAG, "moveItem: allScheduleItems 현재날짜 아이템들: ${updatedAllItems.filter { it.dayIndex == currentState.currentDayIndex }.map { "${it.title}(seq:${it.sequence})" }}")
        
        // UI 상태 확인
        val updatedState = _uiState.value
        Log.d(TAG, "moveItem: 업데이트 후 UI scheduleItems: ${updatedState.scheduleItems.map { "${it.title}(seq:${it.sequence})" }}")
        
        // 즉시 서버에 API 요청
        viewModelScope.launch {
            try {
                Log.d(TAG, "moveItem: 서버에 순서 변경 API 요청 시작")
                
                // anchor와 direction 계산 - 더 정확한 로직
                val (anchorItem, direction) = when {
                    // 아이템이 하나만 있는 경우 - API 호출 불필요
                    reorderedDayItems.size <= 1 -> {
                        Log.d(TAG, "moveItem: 아이템이 1개 이하이므로 순서 변경 불필요")
                        null to ""
                    }
                    // 가장 끝으로 이동한 경우 - 바로 앞 아이템 기준 NEXT
                    toIndex == reorderedDayItems.size - 1 && toIndex > 0 -> {
                        reorderedDayItems[toIndex - 1] to "NEXT"
                    }
                    // 다른 위치로 이동한 경우 - 바로 뒤 아이템 기준 PREV  
                    toIndex < reorderedDayItems.size - 1 -> {
                        reorderedDayItems[toIndex + 1] to "PREV"
                    }
                    // 맨 첫 번째로 이동한 경우 (다음 아이템이 있을 때)
                    toIndex == 0 && reorderedDayItems.size > 1 -> {
                        reorderedDayItems[1] to "PREV"
                    }
                    else -> {
                        Log.w(TAG, "moveItem: 예상치 못한 상황 - 아이템 개수: ${reorderedDayItems.size}, toIndex: $toIndex")
                        null to ""
                    }
                }
                
                if (anchorItem != null && direction.isNotEmpty()) {
                    Log.d(TAG, "moveItem: ${movedItem.title} → ${anchorItem.title} $direction")
                    
                    val planSequenceUpdate = PlanSequenceUpdate(
                        planId = movedItem.id,
                        anchorPlanId = anchorItem.id,
                        direction = direction
                    )
                    
                    val result = updatePlanSequenceUseCase(planSequenceUpdate)
                    result.fold(
                        onSuccess = {
                            Log.d(TAG, "moveItem: 서버 순서 변경 성공")
                        },
                        onFailure = { error ->
                            Log.e(TAG, "moveItem: 서버 순서 변경 실패 - ${error.message}")
                            _uiState.update { it.copy(errorMessage = "순서 변경에 실패했습니다: ${error.message}") }
                            
                            // 실패 시 스케줄 새로고침으로 서버 상태와 동기화
                            currentState.schedule?.scheduleId?.let { scheduleId ->
                                reloadScheduleDetail(scheduleId.toString(), currentState.currentDayIndex)
                            }
                        }
                    )
                } else {
                    Log.d(TAG, "moveItem: anchor 계산 결과가 유효하지 않아 API 호출 생략 (anchorItem: $anchorItem, direction: '$direction')")
                }
            } catch (e: Exception) {
                Log.e(TAG, "moveItem: 예외 발생 - ${e.message}")
                _uiState.update { it.copy(errorMessage = "순서 변경 중 오류가 발생했습니다") }
            }
        }
        
        Log.d(TAG, "moveItem: UI 업데이트 및 서버 요청 완료")
    }

    /**
     * 드래그 중 실시간으로 아이템 순서 미리보기
     * @param fromIndex 원래 위치 인덱스
     * @param toIndex 이동할 위치 인덱스
     */
    fun previewMoveItem(fromIndex: Int, toIndex: Int) {
        Log.d(TAG, "=== previewMoveItem 시작 ===")
        Log.d(TAG, "fromIndex: $fromIndex, toIndex: $toIndex")
        
        val currentState = _uiState.value
        val items = currentState.scheduleItems.toMutableList()
        
        Log.d(TAG, "현재 아이템 개수: ${items.size}")
        Log.d(TAG, "이동 전 순서: ${items.mapIndexed { i, item -> "$i: ${item.title}" }}")

        // 강화된 유효성 검사
        when {
            fromIndex == toIndex -> {
                Log.d(TAG, "previewMoveItem: 이동 없음 (fromIndex == toIndex)")
                return
            }
            items.isEmpty() -> {
                Log.w(TAG, "previewMoveItem: 아이템 리스트가 비어있음")
                return
            }
            fromIndex !in items.indices -> {
                Log.e(TAG, "previewMoveItem: 유효하지 않은 fromIndex=$fromIndex (아이템 개수: ${items.size})")
                return
            }
            toIndex !in items.indices -> {
                Log.e(TAG, "previewMoveItem: 유효하지 않은 toIndex=$toIndex (아이템 개수: ${items.size})")
                return
            }
            fromIndex < 0 || toIndex < 0 -> {
                Log.e(TAG, "previewMoveItem: 음수 인덱스 - fromIndex=$fromIndex, toIndex=$toIndex")
                return
            }
        }

        // 정확한 이동 로직 - 드래그된 아이템을 제거한 후 새로운 위치에 삽입
        val movedItem = items.removeAt(fromIndex)
        items.add(toIndex, movedItem)
        
        Log.d(TAG, "이동 후 순서: ${items.mapIndexed { i, item -> "$i: ${item.title}" }}")

        // UI만 업데이트 (sequence는 나중에)
        _uiState.update { state ->
            state.copy(scheduleItems = items)
        }
        
        Log.d(TAG, "=== previewMoveItem 완료 ===")
    }

    /**
     * 드래그가 취소되거나 이동이 없을 때 원본 순서로 복원
     * @param originalItems 원본 아이템 순서
     */
    fun restoreOriginalOrder(originalItems: List<ScheduleDetailItem>) {
        Log.d(TAG, "=== restoreOriginalOrder ===")
        Log.d(TAG, "원본 순서로 복원: ${originalItems.map { it.title }}")
        
        _uiState.update { state ->
            state.copy(scheduleItems = originalItems)
        }
    }

    /**
     * 일정 조정 모드에서 단일 아이템 선택
     */
    /**
     * 스케줄 조정 모드에서 이동할 아이템 선택
     * @param itemId 선택할 아이템 ID
     */
    fun selectItemForAdjust(itemId: Long) {
        _uiState.update { it.copy(
            selectedItemForAdjust = if (it.selectedItemForAdjust == itemId) null else itemId
        ) }
    }

    /**
     * 일정 당기기/미루기 기능
     */
    /**
     * 선택된 아이템을 이전 날짜로 이동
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

    /**
     * 선택된 아이템을 다음 날짜로 이동
     */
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
     * Plan ID로부터 Place ID를 조회
     * @param planId 조회할 plan ID
     * @return Place ID 또는 null (PlacePlan이 아닌 경우)
     */
    fun getPlaceIdFromPlanId(planId: Long): Long? {
        val schedule = _uiState.value.schedule ?: return null
        val plan = schedule.plans?.find { it.id == planId } ?: return null
        return when (plan) {
            is com.codemon.sulrail.domain.entity.schedule.plan.Plan.PlacePlan -> plan.place.placeId
            else -> null
        }
    }

    /**
     * 특정 아이템을 다른 날로 이동
     */
    /**
     * 아이템을 지정된 날짜로 이동하고 서버에 반영
     * @param itemId 이동할 아이템 ID
     * @param targetDayIndex 목표 날짜 인덱스
     */
    private fun moveItemToDay(itemId: Long, targetDayIndex: Int) {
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

    // ===================================================================================================
    // 10. UI 상태 관리 관련 함수들
    // ===================================================================================================

    /**
     *  일정 추가 context menu 관련
     */

    /**
     * 일정 추가 메뉴 표시/숨기기 토글
     */
    fun toggleAddScheduleMenu() {
        _uiState.update { it.copy(showAddScheduleMenu = !it.showAddScheduleMenu) }
    }

    /**
     * 일정 추가 메뉴 숨기기
     */
    fun hideAddScheduleMenu() {
        _uiState.update { it.copy(showAddScheduleMenu = false) }
    }

    // ===================================================================================================
    // 11. 동행 관련 기능들
    // ===================================================================================================

    /**
     * 탭 변경 (내 여행 / 동행)
     * @param tab 변경할 탭
     */
    fun selectTab(tab: ScheduleTab) {
        val currentState = _uiState.value
        _uiState.update { it.copy(currentTab = tab) }
        
        // 탭 변경 시 지도 마커 업데이트
        updateMapMarkersForCurrentTab(tab, currentState)
        
        // 동행 탭 선택 시 데이터 로딩
        if (tab == ScheduleTab.COMPANION && currentState.companionData.isEmpty()) {
            loadCompanionData()
        }
    }

    /**
     * 동행 데이터 로딩
     */
    private fun loadCompanionData() {
        viewModelScope.launch {
            val currentState = _uiState.value
            val schedule = currentState.schedule
            
            if (schedule == null) {
                Log.w(TAG, "loadCompanionData: 스케줄 정보가 없습니다")
                return@launch
            }

            try {
                Log.d(TAG, "loadCompanionData: 동행 데이터 로딩 시작")
                _uiState.update { it.copy(isLoadingCompanion = true, companionErrorMessage = null) }

                // 현재 선택된 날짜의 date 계산
                val targetDate = schedule.startDate.plusDays(currentState.currentDayIndex.toLong())
                
                val scheduleGuest = ScheduleGuest(
                    scheduleId = schedule.scheduleId,
                    date = targetDate
                )

                Log.d(TAG, "loadCompanionData: API 호출 - scheduleId: ${schedule.scheduleId}, date: $targetDate")

                val result = getScheduleGuestUseCase(scheduleGuest)
                
                result.fold(
                    onSuccess = { mateGuests ->
                        Log.d(TAG, "loadCompanionData: 동행 데이터 로딩 성공 - ${mateGuests.size}개 동행")
                        
                        // 동행 플랜들을 시간순으로 정렬
                        val sortedCompanionItems = sortCompanionPlans(mateGuests)
                        
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoadingCompanion = false,
                                companionData = mateGuests,
                                companionItems = sortedCompanionItems,
                                companionErrorMessage = null
                            )
                        }
                        
                        // 동행 탭이 현재 선택되어 있다면 지도 마커 업데이트
                        val currentState = _uiState.value
                        if (currentState.currentTab == ScheduleTab.COMPANION) {
                            updateMapMarkersForCurrentTab(ScheduleTab.COMPANION, currentState)
                        }
                    },
                    onFailure = { error ->
                        Log.e(TAG, "loadCompanionData: 동행 데이터 로딩 실패: ${error.message}")
                        _uiState.update { it.copy(
                            isLoadingCompanion = false,
                            companionErrorMessage = "동행 데이터를 불러오는 데 실패했습니다: ${error.message}"
                        ) }
                    }
                )

            } catch (e: Exception) {
                Log.e(TAG, "loadCompanionData: 예외 발생: ${e.message}")
                _uiState.update { it.copy(
                    isLoadingCompanion = false,
                    companionErrorMessage = "동행 데이터 로딩 중 오류가 발생했습니다: ${e.message}"
                ) }
            }
        }
    }

    /**
     * 동행 플랜들을 정렬하는 함수
     * 요구사항: 2개 이상의 동행이 있으면 첫 플랜의 시작 시간이 더 빠른 플랜의 목록 전체가 먼저 옴
     * 서로 다른 동행의 구분은 title로 구분
     * 각 동행 그룹에는 헤더가 포함됨
     */
    private fun sortCompanionPlans(mateGuests: List<MateGuest>): List<ScheduleDetailItem> {
        if (mateGuests.isEmpty()) return emptyList()

        // 각 동행의 플랜들을 ScheduleDetailItem으로 변환
        val companionPlanGroups = mateGuests.mapNotNull { mate ->
            val plans = mate.plans ?: return@mapNotNull null
            if (plans.isEmpty()) return@mapNotNull null
            
            val scheduleItems = plans.mapNotNull { plan ->
                ScheduleDetailUiMapper.convertPlanToScheduleDetailItem(plan, mate.title)
            }
            
            if (scheduleItems.isNotEmpty()) {
                CompanionPlanGroup(
                    mateTitle = mate.title,
                    items = scheduleItems,
                    firstPlanStartTime = getFirstPlanStartTime(scheduleItems)
                )
            } else null
        }

        // 첫 플랜의 시작 시간으로 정렬 (빠른 시간이 먼저)
        val sortedGroups = companionPlanGroups.sortedBy { it.firstPlanStartTime }

        // 각 그룹에 헤더를 추가하고 모든 아이템들을 합치기
        val result = mutableListOf<ScheduleDetailItem>()
        var planSequence = 1 // 실제 플랜들에 대한 순서 번호 (헤더 제외)
        
        sortedGroups.forEachIndexed { groupIndex, group ->
            // 동행 그룹 헤더 추가
            val headerItem = ScheduleDetailItem(
                id = -(groupIndex + 1000).toLong(), // 음수로 헤더 ID 생성하여 일반 아이템과 충돌 방지
                title = group.mateTitle,
                subtitle = null,
                type = ScheduleItemType.COMPANION_HEADER,
                time = null,
                sequence = 0, // 헤더는 sequence 0
                dayIndex = 0,
                isCompleted = false
            )
            result.add(headerItem)
            
            // 동행의 플랜들 추가 (sequence 재설정)
            group.items.forEach { item ->
                val updatedItem = item.copy(sequence = planSequence)
                result.add(updatedItem)
                planSequence++
            }
        }

        return result
    }

    /**
     * 플랜 그룹에서 첫 번째 플랜의 시작 시간을 구하는 함수
     */
    private fun getFirstPlanStartTime(items: List<ScheduleDetailItem>): String {
        // 시간이 있는 첫 번째 플랜의 시간을 반환, 없으면 "99:99"로 뒤로 보냄
        return items.find { it.time != null && it.time.isNotBlank() }?.time ?: "99:99"
    }

    /**
     * 날짜 변경 시 동행 데이터 새로고침
     */
    fun refreshCompanionDataOnDayChange() {
        val currentState = _uiState.value
        if (currentState.currentTab == ScheduleTab.COMPANION) {
            // 동행 데이터 초기화 후 새로 로딩
            _uiState.update { it.copy(
                companionData = emptyList(),
                companionItems = emptyList(),
                companionErrorMessage = null
            ) }
            loadCompanionData()
        }
    }

    /**
     * 동행 에러 메시지 클리어
     */
    fun clearCompanionError() {
        _uiState.update { it.copy(companionErrorMessage = null) }
    }
}

/**
 * 동행 플랜 그룹을 위한 데이터 클래스
 */
private data class CompanionPlanGroup(
    val mateTitle: String,
    val items: List<ScheduleDetailItem>,
    val firstPlanStartTime: String
)