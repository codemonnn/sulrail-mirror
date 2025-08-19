package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.presentation.ui.component.LoadingIndicator
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailContent
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.codemon.sulrail.presentation.model.ScheduleDetailUiState
import com.codemon.sulrail.presentation.model.ScheduleMapInteractionCallbacks
import com.codemon.sulrail.presentation.model.ScheduleListInteractionCallbacks
import com.codemon.sulrail.presentation.model.ScheduleDateTabCallbacks

@Composable
fun MateRecruitmentPlansScreen(
    onNavigateBack: () -> Unit,
    viewModel: MateRecruitmentPlansViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val cameraPositionState = rememberCameraPositionState()
    val lazyListState = rememberLazyListState()

    // 에러 메시지 처리
    ErrorMessage(
        errorMessage = uiState.errorMessage,
        onErrorCleared = { viewModel.clearError() }
    )

    // 콜랩싱 스크롤 설정
    val maxMapHeight = 200.dp
    val minMapHeight = 0.dp
    val headerHeight = 60.dp
    
    var scrollOffset by remember { mutableStateOf(0.dp) }
    
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                
                return when {
                    delta < 0 -> { // 위로 스크롤
                        val consumed = (-delta.dp).coerceAtMost(maxMapHeight - scrollOffset)
                        scrollOffset = (scrollOffset + consumed).coerceIn(0.dp, maxMapHeight)
                        Offset(0f, consumed.value)
                    }
                    delta > 0 -> { // 아래로 스크롤
                        val consumed = (delta.dp).coerceAtMost(scrollOffset)
                        scrollOffset = (scrollOffset - consumed).coerceIn(0.dp, maxMapHeight)
                        Offset(0f, consumed.value)
                    }
                    else -> Offset.Zero
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        if (uiState.isLoading) {
            LoadingIndicator(
                color = primaryLight,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            // 콜백 객체들 생성
            val mapInteractionCallbacks = ScheduleMapInteractionCallbacks(
                onToggleMapExpanded = { /* 지도 확장 */ },
                onMarkerClick = { marker ->
                    viewModel.selectMarker(marker.id)
                    val planIndex = uiState.scheduleItems.indexOfFirst { it.id == marker.id }
                    if (planIndex != -1) {
                        viewModel.updateFocusedPlanIndex(planIndex)
                    }
                },
                onMapClick = { /* 지도 클릭 */ },
                onMapStateChange = { /* 지도 상태 변경 */ }
            )
            
            val listInteractionCallbacks = ScheduleListInteractionCallbacks(
                onItemClick = { /* 아이템 클릭 */ },
                onToggleCompletion = { /* 완료 토글 */ },
                onToggleEditSelection = { /* 편집 선택 */ },
                onDragStart = { /* 드래그 시작 */ },
                onDragEnd = { _, _ -> /* 드래그 종료 */ },
                onDrag = { /* 드래그 중 */ }
            )
            
            val dateTabCallbacks = ScheduleDateTabCallbacks(
                onSelectDay = { dayIndex -> viewModel.selectDate(dayIndex) },
                onSelectTab = {},
                onClearCompanionError = {}
            )

            // ScheduleDetailContent 직접 사용
            ScheduleDetailContent(
                uiState = uiState.toScheduleDetailUiState(),
                cameraPositionState = cameraPositionState,
                lazyListState = lazyListState,
                nestedScrollConnection = nestedScrollConnection,
                maxMapHeight = maxMapHeight,
                scrollOffset = scrollOffset,
                headerHeight = headerHeight,
                draggedIndex = -1,
                dragOffset = Offset.Zero,
                targetIndex = -1,
                mapInteractionCallbacks = mapInteractionCallbacks,
                listInteractionCallbacks = listInteractionCallbacks,
                dateTabCallbacks = dateTabCallbacks
            )
        }
    }
}

// MateRecruitmentPlansUiState를 ScheduleDetailUiState로 변환하는 확장 함수
private fun MateRecruitmentPlansUiState.toScheduleDetailUiState() =
    ScheduleDetailUiState(
        isLoading = this.isLoading,
        schedule = null,
        scheduleTitle = "",
        startDate = this.startDate,
        endDate = "", 
        currentDayIndex = this.currentDateIndex,
        totalDays = this.totalDays,
        markers = this.markers,
        routes = this.routes,
        mapState = this.mapState,
        selectedMarker = this.selectedMarker,
        isMapExpanded = false,
        shouldMaintainZoom = false,
        scheduleItems = this.scheduleItems,
        scheduleItemsByDay = emptyMap(),
        allScheduleItems = this.scheduleItems,
        errorMessage = this.errorMessage
    )