package com.codemon.sulrail.presentation.ui.screen.schedule

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.ui.screen.place.Place
import com.codemon.sulrail.presentation.ui.component.map.TravelMapComponent
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarWithTwoActions
import com.codemon.sulrail.presentation.ui.component.SectionTitle
import com.codemon.sulrail.presentation.ui.component.LoadingIndicator
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.presentation.ui.component.schedule.PlaceDetailBottomSheet
import com.codemon.sulrail.presentation.ui.component.schedule.TrainDetailBottomSheet
import com.codemon.sulrail.presentation.ui.component.schedule.ScheduleDetailItemCard
import com.codemon.sulrail.presentation.ui.component.schedule.BottomActionButtons
import com.codemon.sulrail.presentation.ui.component.schedule.AddScheduleContextMenu
import com.codemon.sulrail.presentation.ui.component.schedule.DateSelectorHeader
import com.codemon.sulrail.presentation.ui.component.schedule.TicketInfo
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.rememberCameraPositionState

private const val TAG = "ScheduleDetailScreen"
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleDetailScreen(
    scheduleId: String = "",
    scheduleTitle: String = "",
    isFromAiRecommendation: Boolean = false,
    isFromScheduleMain: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onNavigateToPlaceDetail: (String) -> Unit = {},
    onNavigateToPlaceSearch: (mapState: MapState?, markers: List<TravelMarker>, routes: List<TravelRoute>, currentDay: Int, schedule: Schedule?) -> Unit = { _, _, _, _, _ -> },
    onNavigateToTrainPick: (scheduleId: Long) -> Unit,
    onNavigateToTrainChange: () -> Unit = {},
    selectedPlace: Place? = null,
    selectedPlaceTimestamp: Long = 0L,
    customPlanCreatedTimestamp: Long = 0L,
    returnToDayIndex: Int = -1,
    onPlaceAdded: () -> Unit = {},
    onCustomPlanAdded: () -> Unit = {},
    preservedScheduleData: List<ScheduleDetailItem>? = null,
    onDataPreserved: (List<ScheduleDetailItem>) -> Unit = {},
    viewModel: ScheduleDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val cameraPositionState = rememberCameraPositionState()
    val lazyListState = rememberLazyListState()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val context = LocalContext.current
    
    // 드래그 상태
    var draggedIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var targetIndex by remember { mutableIntStateOf(-1) }
    
    // Bottom Sheet 상태
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<ScheduleDetailItem?>(null) }
    
    // 콜랩싱 스크롤 상태
    val maxMapHeight = 200.dp
    val minMapHeight = 0.dp
    val collapsedHeaderHeight = 60.dp
    
    var mapOffsetHeight by remember { mutableStateOf(0.dp) }
    var headerOffsetHeight by remember { mutableStateOf(0.dp) }
    
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val newMapOffset = mapOffsetHeight + delta.dp
                val newHeaderOffset = headerOffsetHeight + delta.dp
                
                return when {
                    delta < 0 -> { // 위로 스크롤
                        val consumedMapScroll = (mapOffsetHeight - (-maxMapHeight)).coerceAtMost(-delta.dp)
                        mapOffsetHeight = (mapOffsetHeight - consumedMapScroll).coerceIn(-maxMapHeight, 0.dp)
                        
                        val remainingScroll = -delta.dp - consumedMapScroll
                        if (remainingScroll > 0.dp) {
                            val consumedHeaderScroll = (headerOffsetHeight - (-collapsedHeaderHeight)).coerceAtMost(remainingScroll)
                            headerOffsetHeight = (headerOffsetHeight - consumedHeaderScroll).coerceIn(-collapsedHeaderHeight, 0.dp)
                            Offset(0f, (consumedMapScroll + consumedHeaderScroll).value)
                        } else {
                            Offset(0f, consumedMapScroll.value)
                        }
                    }
                    delta > 0 -> { // 아래로 스크롤
                        val consumedHeaderScroll = (headerOffsetHeight + delta.dp).coerceAtMost(0.dp) - headerOffsetHeight
                        headerOffsetHeight = (headerOffsetHeight + consumedHeaderScroll).coerceIn(-collapsedHeaderHeight, 0.dp)
                        
                        val remainingScroll = delta.dp - consumedHeaderScroll
                        if (remainingScroll > 0.dp) {
                            val consumedMapScroll = (mapOffsetHeight + remainingScroll).coerceAtMost(0.dp) - mapOffsetHeight
                            mapOffsetHeight = (mapOffsetHeight + consumedMapScroll).coerceIn(-maxMapHeight, 0.dp)
                            Offset(0f, (consumedHeaderScroll + consumedMapScroll).value)
                        } else {
                            Offset(0f, consumedHeaderScroll.value)
                        }
                    }
                    else -> Offset.Zero
                }
            }
        }
    }

    // 보존된 데이터가 있으면 복원, 없으면 스케줄 로드
    LaunchedEffect(scheduleId, preservedScheduleData) {
        if (preservedScheduleData != null) {
            Log.d(TAG, "ScheduleDetailScreen: Restoring preserved data with ${preservedScheduleData.size} items")
            viewModel.restoreScheduleData(preservedScheduleData)
        } else if (scheduleId.isNotEmpty()) {
            viewModel.loadScheduleDetail(scheduleId)
        }
    }
    
    // 데이터 변경 시 상위로 보존
    LaunchedEffect(uiState.allScheduleItems) {
        if (uiState.allScheduleItems.isNotEmpty()) {
            onDataPreserved(uiState.allScheduleItems)
        }
    }

    // AI 추천 모드 설정
    LaunchedEffect(isFromAiRecommendation) {
        viewModel.setFromAiRecommendation(isFromAiRecommendation)
    }

    // ScheduleMain에서 온 모드 설정
    LaunchedEffect(isFromScheduleMain) {
        viewModel.setFromScheduleMain(isFromScheduleMain)
    }
    
    // 선택된 장소가 있으면 일정에 추가 - 타임스탬프 변경 시마다 실행
    LaunchedEffect(selectedPlaceTimestamp) {
        if (selectedPlaceTimestamp > 0L && selectedPlace != null) {
            viewModel.addSelectedPlace(selectedPlace, returnToDayIndex)
            onPlaceAdded()
        }
    }
    
    // 커스텀 플랜이 생성되면 스케줄 새로고침 - 타임스탬프 변경 시마다 실행
    LaunchedEffect(customPlanCreatedTimestamp) {
        if (customPlanCreatedTimestamp > 0L) {
            viewModel.reloadScheduleDetail(scheduleId, returnToDayIndex)
            onCustomPlanAdded()
        }
    }

    // 에러 처리
    ErrorMessage(
        errorMessage = uiState.errorMessage,
        onErrorCleared = { viewModel.clearError() }
    )

    ScheduleDetailContent(
        uiState = uiState,
        cameraPositionState = cameraPositionState,
        lazyListState = lazyListState,
        nestedScrollConnection = nestedScrollConnection,
        maxMapHeight = maxMapHeight,
        mapOffsetHeight = mapOffsetHeight,
        headerOffsetHeight = headerOffsetHeight,
        draggedIndex = draggedIndex,
        dragOffset = dragOffset,
        targetIndex = targetIndex,
        onNavigateBack = onNavigateBack,
        onItemClick = { item ->
            if (uiState.isEditMode && !uiState.isScheduleAdjustMode) {
                viewModel.toggleItemSelection(item.id)
            } else if (uiState.isScheduleAdjustMode) {
                viewModel.selectItemForAdjust(item.id)
            } else {
                if (item.latitude != null && item.longitude != null) {
                    viewModel.selectMarker(item.id, cameraPositionState)
                }
                selectedItem = item
                showBottomSheet = true
            }
        },
        onToggleCompletion = { itemId -> viewModel.toggleItemCompletion(itemId) },
        onToggleEditSelection = { itemId -> viewModel.toggleItemSelection(itemId) },
        onDragStart = { startIndex ->
            draggedIndex = startIndex
            targetIndex = startIndex
        },
        onDragEnd = { fromIndex, _ ->
            if (fromIndex != targetIndex && fromIndex != -1 && targetIndex != -1) {
                viewModel.moveItem(fromIndex, targetIndex)
            }
            draggedIndex = -1
            dragOffset = Offset.Zero
            targetIndex = -1
        },
        onDrag = { dragAmount ->
            dragOffset = dragOffset + dragAmount
            with(density) {
                val itemHeight = 100.dp.toPx()
                val newTargetIndex = draggedIndex + (dragOffset.y / itemHeight).toInt()
                targetIndex = newTargetIndex.coerceIn(0, uiState.scheduleItems.size - 1)
            }
        },
        onSelectDay = { dayIndex -> viewModel.selectDay(dayIndex) },
        onToggleMapExpanded = { viewModel.toggleMapExpanded() },
        onMarkerClick = { marker -> viewModel.selectMarker(marker.id, cameraPositionState) },
        onMapClick = { latLng -> viewModel.onMapClick(latLng) },
        onMapStateChange = { newState -> viewModel.updateMapState(newState) }
    )

    ScheduleDetailOverlay(
        uiState = uiState,
        scheduleId = scheduleId,
        showBottomSheet = showBottomSheet,
        selectedItem = selectedItem,
        onNavigateToPlaceSearch = { 
            onNavigateToPlaceSearch(uiState.mapState, uiState.markers, uiState.routes, uiState.currentDayIndex, uiState.schedule)
        },
        onNavigateToTrainPick = { onNavigateToTrainPick(uiState.schedule?.scheduleId ?: 0L) },
        onNavigateToTrainChange = onNavigateToTrainChange,
        onNavigateToPlaceDetail = onNavigateToPlaceDetail,
        onBottomSheetDismiss = { 
            showBottomSheet = false
            selectedItem = null
        },
        onItemDelete = { item -> viewModel.deleteSingleItem(item.id) },
        onTimeUpdate = { planId, newTime -> viewModel.updatePlacePlanTime(planId, newTime.toString()) },
        onEditClick = { viewModel.toggleEditMode() },
        onSelectClick = { viewModel.onAiSelectionConfirmed() },
        onDeleteClick = { viewModel.deleteSelectedItems() },
        onEditCompleteClick = { viewModel.completeEditMode(scheduleId) },
        onToggleItemSelection = { itemId -> viewModel.toggleItemSelection(itemId) },
        onAddScheduleClick = { viewModel.toggleAddScheduleMenu() },
        onScheduleAdjustClick = { viewModel.toggleScheduleAdjustMode() },
        onMoveDayEarlier = { viewModel.moveDayEarlier() },
        onMoveDayLater = { viewModel.moveDayLater() },
        onHideAddScheduleMenu = { viewModel.hideAddScheduleMenu() }
    )
}


@Composable
private fun ScheduleDetailContent(
    uiState: ScheduleDetailUiState,
    cameraPositionState: CameraPositionState,
    lazyListState: LazyListState,
    nestedScrollConnection: NestedScrollConnection,
    maxMapHeight: Dp,
    mapOffsetHeight: Dp,
    headerOffsetHeight: Dp,
    draggedIndex: Int,
    dragOffset: Offset,
    targetIndex: Int,
    onNavigateBack: () -> Unit,
    onItemClick: (ScheduleDetailItem) -> Unit,
    onToggleCompletion: (String) -> Unit,
    onToggleEditSelection: (String) -> Unit,
    onDragStart: (Int) -> Unit,
    onDragEnd: (Int, Int) -> Unit,
    onDrag: (Offset) -> Unit,
    onSelectDay: (Int) -> Unit,
    onToggleMapExpanded: () -> Unit,
    onMarkerClick: (TravelMarker) -> Unit,
    onMapClick: (LatLng) -> Unit,
    onMapStateChange: (MapState) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
        ) {
            // 상단 앱바
            CenterAlignedAppBarWithTwoActions(
                title = uiState.scheduleTitle,
                onNavigationClick = onNavigateBack,
                firstActionIcon = R.drawable.ic_shared_fill,
                onFirstActionClick = { /* 공유 기능 */ },
                firstActionContentDescription = "공유",
                secondActionIcon = R.drawable.ic_menu_fill,
                onSecondActionClick = { /* 메뉴 */ },
                secondActionContentDescription = "더보기"
            )

            if (uiState.isLoading) {
                LoadingIndicator(color = primaryLight)
            } else {
                CollapsibleMapSection(
                    uiState = uiState,
                    cameraPositionState = cameraPositionState,
                    maxMapHeight = maxMapHeight,
                    mapOffsetHeight = mapOffsetHeight,
                    headerOffsetHeight = headerOffsetHeight,
                    onToggleMapExpanded = onToggleMapExpanded,
                    onMarkerClick = onMarkerClick,
                    onMapClick = onMapClick,
                    onMapStateChange = onMapStateChange,
                    onSelectDay = onSelectDay
                )

                ScheduleItemListSection(
                    uiState = uiState,
                    lazyListState = lazyListState,
                    headerOffsetHeight = headerOffsetHeight,
                    draggedIndex = draggedIndex,
                    dragOffset = dragOffset,
                    targetIndex = targetIndex,
                    onItemClick = onItemClick,
                    onToggleCompletion = onToggleCompletion,
                    onToggleEditSelection = onToggleEditSelection,
                    onDragStart = onDragStart,
                    onDragEnd = onDragEnd,
                    onDrag = onDrag
                )
            }
        }
    }
}

@Composable
private fun CollapsibleMapSection(
    uiState: ScheduleDetailUiState,
    cameraPositionState: CameraPositionState,
    maxMapHeight: Dp,
    mapOffsetHeight: Dp,
    headerOffsetHeight: Dp,
    onToggleMapExpanded: () -> Unit,
    onMarkerClick: (TravelMarker) -> Unit,
    onMapClick: (LatLng) -> Unit,
    onMapStateChange: (MapState) -> Unit,
    onSelectDay: (Int) -> Unit
) {
    // 지도 (콜랩싱 효과 적용)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(maxMapHeight + mapOffsetHeight)
            .graphicsLayer {
                translationY = mapOffsetHeight.toPx()
            }
    ) {
        if (maxMapHeight + mapOffsetHeight > 0.dp) {
            TravelMapComponent(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onToggleMapExpanded() },
                markers = uiState.markers,
                routes = uiState.routes,
                mapState = uiState.mapState,
                cameraPositionState = rememberCameraPositionState(),
                shouldMaintainZoom = uiState.shouldMaintainZoom,
                onMarkerClick = onMarkerClick,
                onMapClick = onMapClick,
                onMapStateChange = onMapStateChange
            )
        }
    }

    // 날짜 선택기 (콜랩싱 효과 적용 + 지도 침범)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = headerOffsetHeight.toPx()
            }
            .zIndex(2f) // 지도보다 위에 표시
    ) {
        DateSelectorHeader(
            currentDay = uiState.currentDayIndex + 1,
            totalDays = uiState.totalDays,
            startDate = uiState.startDate,
//            endDate = uiState.endDate,
            currentDayIndex = uiState.currentDayIndex,
            onPreviousDay = {
                if (uiState.currentDayIndex > 0) {
                    onSelectDay(uiState.currentDayIndex - 1)
                }
            },
            onNextDay = {
                if (uiState.currentDayIndex < uiState.totalDays - 1) {
                    onSelectDay(uiState.currentDayIndex + 1)
                }
            }
        )
    }
}

@Composable
private fun ScheduleItemListSection(
    uiState: ScheduleDetailUiState,
    lazyListState: androidx.compose.foundation.lazy.LazyListState,
    headerOffsetHeight: androidx.compose.ui.unit.Dp,
    draggedIndex: Int,
    dragOffset: Offset,
    targetIndex: Int,
    onItemClick: (ScheduleDetailItem) -> Unit,
    onToggleCompletion: (String) -> Unit,
    onToggleEditSelection: (String) -> Unit,
    onDragStart: (Int) -> Unit,
    onDragEnd: (Int, Int) -> Unit,
    onDrag: (Offset) -> Unit
) {
    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = headerOffsetHeight.toPx()
            },
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SectionTitle을 LazyColumn 최상단에 추가
        item {
            SectionTitle(
                title = "Day${uiState.currentDayIndex + 1}",
                modifier = Modifier.padding(vertical = 8.dp),
                trailingContent = {
                    TicketInfo(
                        ticketCount = 2, // TODO: 실제 티켓 잔여 개수로 교체
                        seatCount = 2    // TODO: 실제 좌석 잔여 개수로 교체
                    )
                }
            )
        }

        // 일정 리스트
        itemsIndexed(
            items = uiState.scheduleItems,
            key = { _, item -> item.id }
        ) { index, item ->
            ScheduleDetailItemCard(
                item = item,
                index = index,
                isSelected = uiState.selectedMarker?.id == item.id,
                isLast = index == uiState.scheduleItems.size - 1,
                isEditMode = uiState.isEditMode || uiState.isScheduleAdjustMode,
                isSelectedForEdit = uiState.selectedItemsForEdit.contains(item.id),
                isDraggedItem = draggedIndex == index,
                dragOffset = if (draggedIndex == index) dragOffset else Offset.Zero,
                isScheduleAdjustMode = uiState.isScheduleAdjustMode,
                selectedItemForAdjust = uiState.selectedItemForAdjust,
                onClick = { onItemClick(item) },
                onToggleCompletion = { onToggleCompletion(item.id) },
                onToggleEditSelection = { onToggleEditSelection(item.id) },
                onDragStart = onDragStart,
                onDragEnd = onDragEnd,
                onDrag = onDrag
            )
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable 
private fun ScheduleDetailOverlay(
    uiState: ScheduleDetailUiState,
    scheduleId: String,
    showBottomSheet: Boolean,
    selectedItem: ScheduleDetailItem?,
    onNavigateToPlaceSearch: () -> Unit,
    onNavigateToTrainPick: () -> Unit,
    onNavigateToTrainChange: () -> Unit,
    onNavigateToPlaceDetail: (String) -> Unit,
    onBottomSheetDismiss: () -> Unit,
    onItemDelete: (ScheduleDetailItem) -> Unit,
    onTimeUpdate: (String, String) -> Unit,
    onEditClick: () -> Unit,
    onSelectClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditCompleteClick: () -> Unit,
    onToggleItemSelection: (String) -> Unit,
    onAddScheduleClick: () -> Unit,
    onScheduleAdjustClick: () -> Unit,
    onMoveDayEarlier: () -> Unit,
    onMoveDayLater: () -> Unit,
    onHideAddScheduleMenu: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 하단 고정 버튼들
        BottomActionButtons(
            modifier = Modifier.align(Alignment.BottomCenter),
            uiState = uiState,
            onAddPlaceClick = onNavigateToPlaceSearch,
            onAddTrainClick = onNavigateToTrainPick,
            onEditClick = onEditClick,
            onSelectClick = onSelectClick,
            onDeleteClick = onDeleteClick,
            onEditCompleteClick = onEditCompleteClick,
            onToggleItemSelection = onToggleItemSelection,
            onAddScheduleClick = onAddScheduleClick,
            onScheduleAdjustClick = onScheduleAdjustClick,
            onMoveDayEarlier = onMoveDayEarlier,
            onMoveDayLater = onMoveDayLater
        )
        
        // 일정 추가 Context Menu
        if (uiState.showAddScheduleMenu) {
            AddScheduleContextMenu(
                onAddPlaceClick = {
                    onHideAddScheduleMenu()
                    onNavigateToPlaceSearch()
                },
                onAddTrainClick = {
                    onHideAddScheduleMenu()
                    onNavigateToTrainPick()
                },
                onDismiss = onHideAddScheduleMenu
            )
        }
    }
    
    // Bottom Sheet 처리
    BottomSheetHandler(
        showBottomSheet = showBottomSheet,
        selectedItem = selectedItem,
        onDismiss = onBottomSheetDismiss,
        onNavigateToTrainChange = onNavigateToTrainChange,
        onNavigateToPlaceDetail = onNavigateToPlaceDetail,
        onItemDelete = onItemDelete,
        onTimeUpdate = onTimeUpdate
    )
}

@Composable
private fun BottomSheetHandler(
    showBottomSheet: Boolean,
    selectedItem: ScheduleDetailItem?,
    onDismiss: () -> Unit,
    onNavigateToTrainChange: () -> Unit,
    onNavigateToPlaceDetail: (String) -> Unit,
    onItemDelete: (ScheduleDetailItem) -> Unit,
    onTimeUpdate: (String, String) -> Unit
) {
    if (showBottomSheet && selectedItem != null) {
        val item = selectedItem
        
        if (item.type == ScheduleItemType.TRAIN && item.trainInfo != null) {
            // 기차 상세 Bottom Sheet
            val stations = item.title.split("-")
            val departureStation = if (stations.size >= 2) "${stations[0]}역" else "출발역"
            val arrivalStation = if (stations.size >= 2) "${stations[1]}역" else "도착역"
            
            TrainDetailBottomSheet(
                trainName = item.trainInfo.trainNumber ?: item.title,
                departureStation = departureStation,
                arrivalStation = arrivalStation,
                departureTime = item.trainInfo.departureTime,
                arrivalTime = item.trainInfo.arrivalTime,
                duration = item.trainInfo.duration,
                trainType = item.trainInfo.trainType,
                onDismiss = onDismiss,
                onChangeTrainClick = {
                    onDismiss()
                    onNavigateToTrainChange()
                },
                onDeleteClick = {
                    onDismiss()
                    onItemDelete(item)
                }
            )
        } else {
            // 장소 상세 Bottom Sheet
            PlaceDetailBottomSheet(
                placeName = item.title,
                placeCategory = item.subtitle ?: "장소",
                placeAddress = item.address ?: "",
                visitTime = item.time,
                description = item.description,
                planId = item.id,
                onDismiss = onDismiss,
                onLocationClick = {
                    onDismiss()
                    onNavigateToPlaceDetail(item.id)
                },
                onDeleteClick = {
                    onDismiss()
                    onItemDelete(item)
                },
                onTimeUpdate = { planId, newTime ->
                    onTimeUpdate(planId, newTime.toString())
                    onDismiss()
                }
            )
        }
    }
}

