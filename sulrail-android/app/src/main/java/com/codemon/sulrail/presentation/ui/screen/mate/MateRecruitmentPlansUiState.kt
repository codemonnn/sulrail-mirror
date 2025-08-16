package com.codemon.sulrail.presentation.ui.screen.mate

import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import java.time.LocalDate

data class MateRecruitmentPlansUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val mateRecruitmentId: Long,
    val allPlans: List<Plan> = emptyList(),
    val plansByDate: Map<LocalDate, List<Plan>> = emptyMap(),
    val currentDateIndex: Int = 0,
    val currentDatePlans: List<Plan> = emptyList(),
    val scheduleItems: List<ScheduleDetailItem> = emptyList(), // ScheduleDetail 호환용
    val focusedPlanIndex: Int = 0,
    val markers: List<TravelMarker> = emptyList(),
    val routes: List<TravelRoute> = emptyList(),
    val mapState: MapState = MapState(
        cameraPosition = CameraPosition.fromLatLngZoom(
            LatLng(37.5665, 126.9780), // 서울 기본값
            10f
        )
    ),
    val selectedMarker: TravelMarker? = null,
    val dates: List<LocalDate> = emptyList(),
    val startDate: String = "",
    val totalDays: Int = 1
)