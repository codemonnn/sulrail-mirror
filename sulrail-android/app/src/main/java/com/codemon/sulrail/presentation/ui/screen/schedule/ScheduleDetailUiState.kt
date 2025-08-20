package com.codemon.sulrail.presentation.ui.screen.schedule

import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.mate.MateGuest
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng

data class ScheduleDetailUiState(
    val isLoading: Boolean = false,
    val schedule: Schedule? = null,
    val scheduleTitle: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val currentDayIndex: Int = 0,
    val totalDays: Int = 1,
    val markers: List<TravelMarker> = emptyList(),
    val routes: List<TravelRoute> = emptyList(),
    val mapState: MapState = MapState(
        cameraPosition = CameraPosition.fromLatLngZoom(
            LatLng(36.5, 127.5), // 남한 전체 보기 좌표
            6f // 더 넓은 지역이 보이도록 줌 레벨 조정
        )
    ),
    val selectedMarker: TravelMarker? = null,
    val isMapExpanded: Boolean = false,
    val shouldMaintainZoom: Boolean = false,
    val scheduleItems: List<ScheduleDetailItem> = emptyList(), // 현재 표시할 day의 아이템들
    val scheduleItemsByDay: Map<Int, List<ScheduleDetailItem>> = emptyMap(), // day별 아이템 (파생 데이터)
    val allScheduleItems: List<ScheduleDetailItem> = emptyList(), // 모든 day의 전체 아이템 (단일 소스)
    val errorMessage: String? = null,

    val isFromAiRecommendation: Boolean = false, // AI 추천으로 생성된 일정인지
    val isAiSelectionMode: Boolean = false, // AI 추천 후 "선택" 버튼을 아직 누르지 않은 상태
    val isAiRecreating: Boolean = false, // AI 재생성 중인지 여부
    val isEditMode: Boolean = false, // 편집 모드 여부
    val selectedItemsForEdit: Set<Long> = emptySet(), // 편집 모드에서 선택된 아이템들
    val isFromScheduleMain: Boolean = false, // ScheduleMain에서 온 일정인지
    val isScheduleAdjustMode: Boolean = false, // 일정 조정 모드 여부
    val showAddScheduleMenu: Boolean = false, // 일정 추가 context menu 표시 여부
    val selectedItemForAdjust: Long? = null, // 일정 조정 모드에서 선택된 단일 아이템

    // 동행 관련 상태
    val currentTab: ScheduleTab = ScheduleTab.MY_TRAVEL, // 현재 선택된 탭
    val isLoadingCompanion: Boolean = false, // 동행 데이터 로딩 중 여부
    val companionData: List<MateGuest> = emptyList(), // 동행 데이터
    val companionItems: List<ScheduleDetailItem> = emptyList(), // 동행 플랜들을 ScheduleDetailItem으로 변환
    val companionErrorMessage: String? = null // 동행 데이터 로딩 에러 메시지
)

data class ScheduleDetailItem(
    val id: Long,
    val title: String,
    val subtitle: String? = null,
    val type: ScheduleItemType,
    val time: String? = null,
    val distance: String? = null,
    val description: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val sequence: Int = 0,
    val isCompleted: Boolean = false,
    val trainInfo: TrainInfo? = null,
    val dayIndex: Int = 0  // 여행 일차 (0부터 시작)
)

data class TrainInfo(
    val trainType: String, // KTX, ITX 등
    val departureTime: String,
    val arrivalTime: String,
    val duration: String,
    val trainNumber: String? = null,
    val seatType: String? = null
)

enum class ScheduleItemType {
    ATTRACTION,     // 명소
    SHOP,          // 가게
    RESTAURANT,     // 음식점
    FESTIVAL,      // 축제
    ACCOMMODATION,  // 숙소
    MARKET,        // 시장
    TRAIN,         // 기차
    CUSTOM,        // 사용자 정의
    COMPANION_HEADER // 동행 그룹 헤더
}

enum class ScheduleTab {
    MY_TRAVEL,  // 내 여행
    COMPANION   // 동행
}

data class DayInfo(
    val dayIndex: Int,
    val date: String,
    val dayOfWeek: String,
    val itemCount: Int,
    val isToday: Boolean = false
)