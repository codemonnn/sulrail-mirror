package com.codemon.sulrail.presentation.model

import com.codemon.sulrail.domain.entity.place.PlaceCardDetail
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute

/**
 * 네비게이션 관련 콜백들을 그룹화한 데이터 클래스
 */
data class ScheduleNavigationCallbacks(
    val onNavigateBack: () -> Unit = {},
    val onNavigateToPlaceDetail: (Long) -> Unit = {},
    val onNavigateToPlaceSearch: (MapState?, List<TravelMarker>, List<TravelRoute>, Int, Schedule?) -> Unit = { _, _, _, _, _ -> },
    val onNavigateToTrainPick: (Long) -> Unit = {},
    val onNavigateToTrainChange: () -> Unit = {}
)

/**
 * 스케줄 설정 관련 매개변수들을 그룹화한 데이터 클래스
 */
data class ScheduleDetailConfig(
    val scheduleId: String = "",
    val scheduleTitle: String = "",
    val isFromAiRecommendation: Boolean = false,
    val isFromScheduleMain: Boolean = false,
    val reloadTimestamp: Long = 0L
)

/**
 * 장소/플랜 선택 상태 관련 매개변수들을 그룹화한 데이터 클래스
 */
data class SchedulePlaceSelectionState(
    val selectedPlace: PlaceCardDetail? = null,
    val selectedPlaceTimestamp: Long = 0L,
    val customPlanCreatedTimestamp: Long = 0L,
    val returnToDayIndex: Int = -1
)

/**
 * 데이터 보존 관련 매개변수들을 그룹화한 데이터 클래스
 */
data class ScheduleDataPreservation(
    val preservedScheduleData: List<ScheduleDetailItem>? = null,
    val onDataPreserved: (List<ScheduleDetailItem>) -> Unit = {},
    val onPlaceAdded: () -> Unit = {},
    val onCustomPlanAdded: () -> Unit = {}
)