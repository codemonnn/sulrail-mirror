package com.codemon.sulrail.presentation.ui.screen.schedule

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.ui.screen.place.Place
import com.codemon.sulrail.presentation.ui.component.map.TravelMapComponent
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarWithTwoActions
import com.codemon.sulrail.presentation.ui.component.SectionTitle
import com.codemon.sulrail.presentation.ui.component.schedule.PlaceDetailBottomSheet
import com.codemon.sulrail.presentation.ui.component.schedule.TrainDetailBottomSheet
import com.codemon.sulrail.presentation.ui.component.schedule.ScheduleDetailItemCard
import com.codemon.sulrail.presentation.ui.component.schedule.BottomActionButtons
import com.codemon.sulrail.presentation.ui.component.schedule.AddScheduleContextMenu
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
    onNavigateToPlaceSearch: (mapState: com.codemon.sulrail.presentation.ui.component.map.MapState?, markers: List<com.codemon.sulrail.presentation.ui.component.map.TravelMarker>, routes: List<com.codemon.sulrail.presentation.ui.component.map.TravelRoute>, currentDay: Int, schedule: com.codemon.sulrail.domain.entity.schedule.Schedule?) -> Unit = { _, _, _, _, _ -> },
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
    uiState.errorMessage?.let { error ->
        LaunchedEffect(error) {
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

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
            title = uiState.scheduleTitle ,
            onNavigationClick = onNavigateBack,
            firstActionIcon = R.drawable.ic_shared_fill,
            onFirstActionClick = { /* 공유 기능 */ },
            firstActionContentDescription = "공유",
            secondActionIcon = R.drawable.ic_menu_fill,
            onSecondActionClick = { /* 메뉴 */ },
            secondActionContentDescription = "더보기"
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = primaryLight)
            }
        } else {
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
                            .clickable { viewModel.toggleMapExpanded() },
                        markers = uiState.markers,
                        routes = uiState.routes,
                        mapState = uiState.mapState,
                        cameraPositionState = cameraPositionState,
                        shouldMaintainZoom = uiState.shouldMaintainZoom,
                        onMarkerClick = { marker ->
                            viewModel.selectMarker(marker.id, cameraPositionState)
                        },
                        onMapClick = { latLng ->
                            viewModel.onMapClick(latLng)
                        },
                        onMapStateChange = { newState ->
                            viewModel.updateMapState(newState)
                        }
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
                    endDate = uiState.endDate,
                    currentDayIndex = uiState.currentDayIndex,
                    onPreviousDay = {
                        if (uiState.currentDayIndex > 0) {
                            viewModel.selectDay(uiState.currentDayIndex - 1)
                        }
                    },
                    onNextDay = {
                        if (uiState.currentDayIndex < uiState.totalDays - 1) {
                            viewModel.selectDay(uiState.currentDayIndex + 1)
                        }
                    }
                )
            }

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
                        onClick = {
                            if (uiState.isEditMode && !uiState.isScheduleAdjustMode) {
                                viewModel.toggleItemSelection(item.id)
                            } else if (uiState.isScheduleAdjustMode) {
                                viewModel.selectItemForAdjust(item.id)
                            } else {
                                if (item.latitude != null && item.longitude != null) {
                                    viewModel.selectMarker(item.id, cameraPositionState)
                                }
                                // Bottom Sheet 표시
                                selectedItem = item
                                showBottomSheet = true
                            }
                        },
                        onToggleCompletion = {
                            viewModel.toggleItemCompletion(item.id)
                        },
                        onToggleEditSelection = {
                            viewModel.toggleItemSelection(item.id)
                        },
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
                            // 드래그 위치에 따라 target index 계산
                            with(density) {
                                val itemHeight = 100.dp.toPx() // 대략적인 아이템 높이
                                val newTargetIndex = draggedIndex + (dragOffset.y / itemHeight).toInt()
                                targetIndex = newTargetIndex.coerceIn(0, uiState.scheduleItems.size - 1)
                            }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
        }

        // 하단 고정 버튼들
        BottomActionButtons(
            modifier = Modifier.align(Alignment.BottomCenter),
            uiState = uiState,
            onAddPlaceClick = { 
                onNavigateToPlaceSearch(uiState.mapState, uiState.markers, uiState.routes, uiState.currentDayIndex, uiState.schedule)
            },
            onAddTrainClick = {
                onNavigateToTrainPick(uiState.schedule?.scheduleId ?: 0L)
            },
            onEditClick = { viewModel.toggleEditMode() },
            onSelectClick = { viewModel.onAiSelectionConfirmed() },
            onDeleteClick = { viewModel.deleteSelectedItems() },
            onEditCompleteClick = { viewModel.completeEditMode(scheduleId) },
            onToggleItemSelection = { itemId -> viewModel.toggleItemSelection(itemId) },
            onAddScheduleClick = { viewModel.toggleAddScheduleMenu() },
            onScheduleAdjustClick = { viewModel.toggleScheduleAdjustMode() },
            onMoveDayEarlier = { viewModel.moveDayEarlier() },
            onMoveDayLater = { viewModel.moveDayLater() }
        )
        
        // 일정 추가 Context Menu
        if (uiState.showAddScheduleMenu) {
            AddScheduleContextMenu(
                onAddPlaceClick = {
                    viewModel.hideAddScheduleMenu()
                    onNavigateToPlaceSearch(uiState.mapState, uiState.markers, uiState.routes, uiState.currentDayIndex, uiState.schedule)
                },
                onAddTrainClick = {
                    viewModel.hideAddScheduleMenu()
                    onNavigateToTrainPick(scheduleId.toLong())
                },
                onDismiss = {
                    viewModel.hideAddScheduleMenu()
                }
            )
        }
    }
    
    // Bottom Sheet 분기처리
    if (showBottomSheet && selectedItem != null) {
        val item = selectedItem!!
        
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
                onDismiss = {
                    showBottomSheet = false
                    selectedItem = null
                },
                onChangeTrainClick = {
                    showBottomSheet = false
                    selectedItem = null
                    onNavigateToTrainChange()
                },
                onDeleteClick = {
                    showBottomSheet = false
                    val itemToDelete = selectedItem
                    selectedItem = null
                    // 개별 아이템 삭제
                    itemToDelete?.let { viewModel.deleteSingleItem(it.id) }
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
                onDismiss = {
                    showBottomSheet = false
                    selectedItem = null
                },
                onLocationClick = {
                    showBottomSheet = false
                    selectedItem = null
                    onNavigateToPlaceDetail(item.id)
                },
                onDeleteClick = {
                    showBottomSheet = false
                    val itemToDelete = selectedItem
                    selectedItem = null
                    // 개별 아이템 삭제
                    itemToDelete?.let { viewModel.deleteSingleItem(it.id) }
                },
                onTimeUpdate = { planId, newTime ->
                    viewModel.updatePlacePlanTime(planId, newTime.toString())
                    showBottomSheet = false
                    selectedItem = null
                }
            )
        }
    }
}

@Composable
private fun DateSelectorHeader(
    currentDay: Int,
    totalDays: Int,
    startDate: String,
    endDate: String,
    currentDayIndex: Int,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = primaryLight),
        shape = RoundedCornerShape(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
                IconButton(
                    onClick = onPreviousDay,
                    enabled = currentDay > 1
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_left_fill),
                        contentDescription = "이전 날",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val formattedDate = formatDateString(startDate, currentDayIndex)
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                IconButton(
                    onClick = onNextDay,
                    enabled = currentDay < totalDays
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right_fill),
                        contentDescription = "다음 날",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
        }
    }
}

/**
 * 일정 섹션에 티켓/좌석 정보를 표시하는 티켓 정보 컴포넌트
 */
@Composable
private fun TicketInfo(
    ticketCount: Int,
    seatCount: Int,
    modifier: Modifier = Modifier,
    iconColor: Color = MaterialTheme.colorScheme.onSurface,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 티켓 아이콘과 개수
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ConfirmationNumber,
                contentDescription = "티켓",
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "KTX",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )
            Text(
                text = "x$ticketCount",
                style = MaterialTheme.typography.bodySmall,
                color = textColor
            )
        }

        // 좌석 아이콘과 개수
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.EventSeat,
                contentDescription = "좌석",
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "지정좌석",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )
            Text(
                text = "x$seatCount",
                style = MaterialTheme.typography.bodySmall,
                color = textColor
            )
        }
    }
}

/**
 * 날짜 형식 변환 함수
 */
private fun formatDateString(startDate: String, dayOffset: Int): String {
    return try {
        val parts = startDate.split(".")
        if (parts.size >= 3) {
            val year = parts[0].toInt()
            val month = parts[1].toInt()
            val day = parts[2].toInt()
            
            val calendar = java.util.Calendar.getInstance()
            calendar.set(year, month - 1, day)
            calendar.add(java.util.Calendar.DAY_OF_MONTH, dayOffset)
            
            val dayOfWeek = when (calendar.get(java.util.Calendar.DAY_OF_WEEK)) {
                java.util.Calendar.SUNDAY -> "일요일"
                java.util.Calendar.MONDAY -> "월요일"
                java.util.Calendar.TUESDAY -> "화요일"
                java.util.Calendar.WEDNESDAY -> "수요일"
                java.util.Calendar.THURSDAY -> "목요일"
                java.util.Calendar.FRIDAY -> "금요일"
                java.util.Calendar.SATURDAY -> "토요일"
                else -> ""
            }
            
            "${calendar.get(java.util.Calendar.MONTH) + 1}월${calendar.get(java.util.Calendar.DAY_OF_MONTH)}일($dayOfWeek)"
        } else {
            "$startDate"
        }
    } catch (e: Exception) {
        "$startDate"
    }
}
