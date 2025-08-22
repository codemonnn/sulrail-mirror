package com.codemon.sulrail.presentation.model

/**
 * ScheduleDetailOverlay와 BottomSheet 관련 콜백들을 그룹화한 데이터 클래스
 */
data class ScheduleDetailBottomSheetCallbacks(
    val onBottomSheetDismiss: () -> Unit = {},
    val onItemDelete: (ScheduleDetailItem) -> Unit = {},
    val onTimeUpdate: (Long, String) -> Unit = { _, _ -> },
    val onNavigateToTrainChange: () -> Unit = {},
    val onNavigateToPlaceDetail: (Long) -> Unit = {}
)

/**
 * ScheduleDetailOverlay의 액션 버튼 관련 콜백들을 그룹화한 데이터 클래스
 */
data class ScheduleDetailActionCallbacks(
    val onEditClick: () -> Unit = {},
    val onSelectClick: () -> Unit = {},
    val onDeleteClick: () -> Unit = {},
    val onEditCompleteClick: () -> Unit = {},
    val onToggleItemSelection: (Long) -> Unit = {},
    val onHideAddScheduleMenu: () -> Unit = {},
    val onRecreateClick: () -> Unit = {}
)

/**
 * ScheduleDetailOverlay의 전체 상태와 콜백을 묶은 데이터 클래스
 */
data class ScheduleDetailOverlayState(
    val showBottomSheet: Boolean = false,
    val selectedItem: ScheduleDetailItem? = null,
    val scheduleId: String = ""
)