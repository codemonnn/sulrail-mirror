package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.usecase.mate.GetMateRecruitmentPlansUseCase
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.MarkerType
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleItemType
import com.codemon.sulrail.presentation.ui.screen.schedule.TrainInfo
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class MateRecruitmentPlansViewModel @Inject constructor(
    private val getMateRecruitmentPlansUseCase: GetMateRecruitmentPlansUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateRecruitmentPlansUiState(
        mateRecruitmentId = savedStateHandle.get<Long>("mateRecruitmentId") ?: 0L
    ))
    val uiState: StateFlow<MateRecruitmentPlansUiState> = _uiState.asStateFlow()

    init {
        loadMateRecruitmentPlans()
    }

    private fun loadMateRecruitmentPlans() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            getMateRecruitmentPlansUseCase(uiState.value.mateRecruitmentId)
                .onSuccess { plans ->
                    val plansByDate = plans.groupBy { it.date }.toSortedMap()
                    val dates = plansByDate.keys.toList()
                    
                    val currentDatePlans = if (dates.isNotEmpty()) plansByDate[dates[0]] ?: emptyList() else emptyList()
                    val scheduleItems = currentDatePlans.map { planToScheduleDetailItem(it, 0) }
                    
                    val startDateStr = if (dates.isNotEmpty()) {
                        dates[0].format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))
                    } else ""
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allPlans = plans,
                        plansByDate = plansByDate,
                        dates = dates,
                        currentDatePlans = currentDatePlans,
                        scheduleItems = scheduleItems,
                        focusedPlanIndex = 0,
                        startDate = startDateStr,
                        totalDays = dates.size
                    )
                    
                    updateMarkersAndRoutes()
                    updateMapStateForCurrentDate()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "플랜을 불러오는 중 오류가 발생했습니다."
                    )
                }
        }
    }

    fun selectDate(dateIndex: Int) {
        val currentState = _uiState.value
        if (dateIndex in 0 until currentState.dates.size) {
            val selectedDate = currentState.dates[dateIndex]
            val selectedDatePlans = currentState.plansByDate[selectedDate] ?: emptyList()
            val scheduleItems = selectedDatePlans.map { planToScheduleDetailItem(it, dateIndex) }
            
            _uiState.value = currentState.copy(
                currentDateIndex = dateIndex,
                currentDatePlans = selectedDatePlans,
                scheduleItems = scheduleItems,
                focusedPlanIndex = 0
            )
            
            updateMarkersAndRoutes()
            updateMapStateForCurrentDate()
        }
    }

    fun updateFocusedPlanIndex(index: Int) {
        val currentState = _uiState.value
        if (index in 0 until currentState.currentDatePlans.size) {
            _uiState.value = currentState.copy(focusedPlanIndex = index)
            updateMarkersAndRoutes()
        }
    }

    fun selectMarker(markerId: Long) {
        val currentState = _uiState.value
        val selectedMarker = currentState.markers.find { it.id == markerId }
        _uiState.value = currentState.copy(selectedMarker = selectedMarker)
    }

    private fun updateMarkersAndRoutes() {
        val currentState = _uiState.value
        val currentPlans = currentState.currentDatePlans
        
        val markers = currentPlans.mapIndexedNotNull { index, plan ->
            val latLng = getLatLngFromPlan(plan)
            if (latLng != null) {
                TravelMarker(
                    id = plan.id,
                    position = latLng,
                    title = getPlanTitle(plan),
                    subtitle = getPlanSubtitle(plan),
                    type = getMarkerType(plan),
                    number = plan.index,
                    isSelected = index == currentState.focusedPlanIndex
                )
            } else null
        }
        
        val routes = createRoutesFromPlans(currentPlans)
        
        _uiState.value = currentState.copy(
            markers = markers,
            routes = routes
        )
    }

    private fun updateMapStateForCurrentDate() {
        val currentState = _uiState.value
        val currentPlans = currentState.currentDatePlans
        
        if (currentPlans.isNotEmpty()) {
            val firstPlan = currentPlans[0]
            val latLng = getLatLngFromPlan(firstPlan)
            
            if (latLng != null) {
                _uiState.value = currentState.copy(
                    mapState = MapState(
                        cameraPosition = CameraPosition.fromLatLngZoom(latLng, 12f)
                    )
                )
            }
        }
    }

    private fun getLatLngFromPlan(plan: Plan): LatLng? {
        return when (plan) {
            is Plan.PlacePlan -> LatLng(plan.place.latitude, plan.place.longitude)
            is Plan.CustomPlan -> LatLng(plan.latitude, plan.longitude)
            is Plan.TrainPlan -> null // 기차 플랜은 지도에 표시하지 않음
        }
    }

    private fun getPlanTitle(plan: Plan): String {
        return when (plan) {
            is Plan.PlacePlan -> plan.place.name
            is Plan.CustomPlan -> plan.title
            is Plan.TrainPlan -> "${plan.departureStation.name} → ${plan.arrivalStation.name}"
        }
    }

    private fun getPlanSubtitle(plan: Plan): String {
        return when (plan) {
            is Plan.PlacePlan -> plan.place.firstCategory + "·" + plan.place.secondCategory
            is Plan.CustomPlan -> "커스텀 플랜"
            is Plan.TrainPlan -> plan.trainType
        }
    }

    private fun getMarkerType(plan: Plan): MarkerType {
        return when (plan) {
            is Plan.PlacePlan -> {
                when (plan.place.firstCategory) {
                    "관광지" -> MarkerType.ATTRACTION
                    "음식점" -> MarkerType.RESTAURANT
                    "숙박" -> MarkerType.ACCOMMODATION
                    "쇼핑" -> MarkerType.SHOP
                    "시장" -> MarkerType.MARKET
                    "축제" -> MarkerType.FESTIVAL
                    else -> MarkerType.ATTRACTION
                }
            }
            is Plan.CustomPlan -> MarkerType.CUSTOM
            is Plan.TrainPlan -> MarkerType.TRAIN
        }
    }

    private fun createRoutesFromPlans(plans: List<Plan>): List<TravelRoute> {
        val routes = mutableListOf<TravelRoute>()
        
        for (i in 0 until plans.size - 1) {
            val currentLatLng = getLatLngFromPlan(plans[i])
            val nextLatLng = getLatLngFromPlan(plans[i + 1])
            
            if (currentLatLng != null && nextLatLng != null) {
                routes.add(
                    TravelRoute(
                        id = "${plans[i].id}_${plans[i + 1].id}",
                        points = listOf(currentLatLng, nextLatLng)
                    )
                )
            }
        }
        
        return routes
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun planToScheduleDetailItem(plan: Plan, dayIndex: Int): ScheduleDetailItem {
        return when (plan) {
            is Plan.PlacePlan -> ScheduleDetailItem(
                id = plan.id,
                title = plan.place.name,
                subtitle = "${plan.place.firstCategory}·${plan.place.secondCategory}",
                type = getScheduleItemType(plan.place.firstCategory),
                time = plan.startTime?.format(DateTimeFormatter.ofPattern("HH:mm")),
                distance = plan.distance?.let { formatDistance(it) },
                description = null,
                address = plan.place.streetAddress?.takeIf { it.isNotEmpty() } 
                    ?: plan.place.lotAddress?.takeIf { it.isNotEmpty() },
                latitude = plan.place.latitude,
                longitude = plan.place.longitude,
                sequence = plan.index,
                isCompleted = false,
                trainInfo = null,
                dayIndex = dayIndex
            )
            is Plan.TrainPlan -> ScheduleDetailItem(
                id = plan.id,
                title = "${plan.departureStation.name} → ${plan.arrivalStation.name}",
                subtitle = plan.trainType,
                type = ScheduleItemType.TRAIN,
                time = plan.departureTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                distance = plan.distance?.let { formatDistance(it) },
                description = null,
                address = null,
                latitude = null,
                longitude = null,
                sequence = plan.index,
                isCompleted = false,
                trainInfo = TrainInfo(
                    trainType = plan.trainType,
                    departureTime = plan.departureTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                    arrivalTime = plan.arrivalTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                    duration = "${java.time.Duration.between(plan.departureTime, plan.arrivalTime).toMinutes()}분"
                ),
                dayIndex = dayIndex
            )
            is Plan.CustomPlan -> ScheduleDetailItem(
                id = plan.id,
                title = plan.title,
                subtitle = "커스텀 플랜",
                type = ScheduleItemType.CUSTOM,
                time = plan.startTime?.format(DateTimeFormatter.ofPattern("HH:mm")),
                distance = plan.distance?.let { formatDistance(it) },
                description = plan.content,
                address = plan.address,
                latitude = plan.latitude,
                longitude = plan.longitude,
                sequence = plan.index,
                isCompleted = false,
                trainInfo = null,
                dayIndex = dayIndex
            )
        }
    }

    private fun getScheduleItemType(category: String): ScheduleItemType {
        return when (category) {
            "관광지" -> ScheduleItemType.ATTRACTION
            "음식점" -> ScheduleItemType.RESTAURANT
            "숙박" -> ScheduleItemType.ACCOMMODATION
            "쇼핑" -> ScheduleItemType.SHOP
            "시장" -> ScheduleItemType.MARKET
            "축제" -> ScheduleItemType.FESTIVAL
            else -> ScheduleItemType.ATTRACTION
        }
    }

    private fun formatDistance(distance: Double): String {
        return when {
            distance >= 1000 -> String.format("%.1fkm", distance / 1000)
            else -> String.format("%.0fm", distance)
        }
    }
}