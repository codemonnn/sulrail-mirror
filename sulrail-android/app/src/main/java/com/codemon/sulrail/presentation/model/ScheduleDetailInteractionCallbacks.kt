package com.codemon.sulrail.presentation.model

import androidx.compose.ui.geometry.Offset
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.google.android.gms.maps.model.LatLng

/**
 * 지도 상호작용 관련 콜백들을 그룹화한 데이터 클래스
 */
data class ScheduleMapInteractionCallbacks(
    val onToggleMapExpanded: () -> Unit = {},
    val onMarkerClick: (TravelMarker) -> Unit = {},
    val onMapClick: (LatLng) -> Unit = {},
    val onMapStateChange: (MapState) -> Unit = {}
)

/**
 * 리스트 상호작용 관련 콜백들을 그룹화한 데이터 클래스
 */
data class ScheduleListInteractionCallbacks(
    val onItemClick: (ScheduleDetailItem) -> Unit = {},
    val onToggleCompletion: (Long) -> Unit = {},
    val onToggleEditSelection: (Long) -> Unit = {},
    val onDragStart: (Int) -> Unit = {},
    val onDragEnd: (Int, Int) -> Unit = { _, _ -> },
    val onDrag: (Offset) -> Unit = {}
)

/**
 * 날짜/탭 선택 관련 콜백들을 그룹화한 데이터 클래스
 */
data class ScheduleDateTabCallbacks(
    val onSelectDay: (Int) -> Unit = {},
    val onSelectTab: (ScheduleTab) -> Unit = {},
    val onClearCompanionError: () -> Unit = {}
)