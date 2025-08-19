package com.codemon.sulrail.presentation.ui.screen.schedule

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.domain.entity.place.PlaceCardDetail
import com.codemon.sulrail.presentation.model.ScheduleDetailItem
import com.codemon.sulrail.presentation.model.ScheduleDetailUiState
import com.codemon.sulrail.presentation.model.ScheduleItemType
import com.codemon.sulrail.presentation.model.ScheduleTab
import com.codemon.sulrail.presentation.ui.component.map.TravelMapComponent
import com.codemon.sulrail.presentation.ui.component.SectionTitle
import com.codemon.sulrail.presentation.ui.component.LoadingIndicator
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.presentation.ui.component.LoadingAi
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
import com.codemon.sulrail.presentation.ui.component.schedule.ScheduleTabRow
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.rememberCameraPositionState

private const val TAG = "ScheduleDetailScreen"

/**
 * 스케줄 상세 화면 메인 Composable
 * 여행 일정의 상세 정보를 표시하고 편집할 수 있는 화면
 * 지도, 일정 목록, 편집 기능, Bottom Sheet 등을 포함
 *
 * @param scheduleId 표시할 스케줄의 고유 ID
 * @param scheduleTitle 스케줄 제목 (Navigation에서 전달)
 * @param isFromAiRecommendation AI 추천에서 왔는지 여부 (AI 선택 모드 활성화)
 * @param isFromScheduleMain ScheduleMain에서 왔는지 여부 (백 네비게이션 처리)
 * @param onNavigateBack 뒤로 가기 버튼 클릭 시 호출되는 콜백
 * @param onNavigateToPlaceDetail 장소 상세 화면으로 이동하는 콜백 (placeId 전달)
 * @param onNavigateToPlaceSearch 장소 검색 화면으로 이동하는 콜백 (지도 상태, 마커, 경로, 현재 날짜, 스케줄 전달)
 * @param onNavigateToTrainPick 기차 선택 화면으로 이동하는 콜백 (scheduleId 전달)
 * @param onNavigateToTrainChange 기차 변경 화면으로 이동하는 콜백
 * @param selectedPlace PlaceSearch에서 선택된 장소 정보 (추가할 장소)
 * @param selectedPlaceTimestamp 장소 선택 타임스탬프 (변경 감지용)
 * @param customPlanCreatedTimestamp 커스텀 플랜 생성 타임스탬프 (변경 감지용)
 * @param returnToDayIndex PlaceSearch에서 돌아올 날짜 인덱스
 * @param onPlaceAdded 장소 추가 완료 시 호출되는 콜백
 * @param onCustomPlanAdded 커스텀 플랜 추가 완료 시 호출되는 콜백
 * @param preservedScheduleData Navigation에서 보존된 스케줄 데이터
 * @param onDataPreserved 스케줄 데이터 보존을 위한 콜백
 * @param viewModel 스케줄 상세 화면의 ViewModel
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleDetailScreen(
    scheduleId: String = "",
    scheduleTitle: String = "",
    isFromAiRecommendation: Boolean = false,
    isFromScheduleMain: Boolean = false,
    reloadTimestamp: Long = 0L,
    onNavigateBack: () -> Unit = {},
    onNavigateToPlaceDetail: (Long) -> Unit = {},
    onNavigateToPlaceSearch: (mapState: MapState?, markers: List<TravelMarker>, routes: List<TravelRoute>, currentDay: Int, schedule: Schedule?) -> Unit = { _, _, _, _, _ -> },
    onNavigateToTrainPick: (scheduleId: Long) -> Unit,
    onNavigateToTrainChange: () -> Unit = {},
    selectedPlace: PlaceCardDetail? = null,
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
    val cameraPositionState = rememberCameraPositionState {
        // 남한 전체 보기 좌표로 명시적 초기화
        val initialPosition = CameraPosition.fromLatLngZoom(LatLng(36.5, 127.5), 6f)
        initialPosition
    }
    val lazyListState = rememberLazyListState()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val context = LocalContext.current

    // AI 재생성 중이거나 AI 모드에서 처음 로딩 중일 때 LoadingAi 표시
    if (uiState.isAiRecreating || (uiState.isFromAiRecommendation && uiState.isLoading && uiState.allScheduleItems.isEmpty())) {
        LoadingAi(
            estimatedTimeSeconds = 300, // AI 생성/재생성은 약 5분 예상
            travelDays = uiState.totalDays
        )
        return
    }
    
    // 시스템 뒤로가기 버튼 처리
    BackHandler {
        onNavigateBack()
    }
    
    // 드래그 상태
    var draggedIndex by remember { mutableIntStateOf(-1) } // 드래그 시작한 원본 인덱스 (변경되지 않음)
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var targetIndex by remember { mutableIntStateOf(-1) } // 현재 드롭할 위치
    var originalItemsOrder by remember { mutableStateOf(emptyList<ScheduleDetailItem>()) } // 드래그 시작 시점의 원본 순서
    
    // 데이터 변경 시 드래그 상태 초기화
    LaunchedEffect(uiState.allScheduleItems) {
        if (draggedIndex != -1) {
            draggedIndex = -1
            dragOffset = Offset.Zero
            targetIndex = -1
            originalItemsOrder = emptyList()
        }
    }
    
    // Bottom Sheet 상태
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<ScheduleDetailItem?>(null) }
    
    // 콜랩싱 스크롤 상태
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

    // 초기 설정 - 한 번만 실행
    LaunchedEffect(scheduleId, isFromAiRecommendation, isFromScheduleMain) {
        // 모드 설정
        viewModel.setFromAiRecommendation(isFromAiRecommendation)
        viewModel.setFromScheduleMain(isFromScheduleMain)
        
        // 데이터 로딩 - preserved data 우선
        if (preservedScheduleData != null && !isFromAiRecommendation) {
            Log.d(TAG, "ScheduleDetailScreen: Restoring preserved data with ${preservedScheduleData.size} items")
            viewModel.restoreScheduleData(preservedScheduleData)
        } else if (scheduleId.isNotEmpty()) {
            Log.d(TAG, "ScheduleDetailScreen: Loading schedule detail - scheduleId: $scheduleId, isFromAi: $isFromAiRecommendation")
            viewModel.loadScheduleDetail(scheduleId, isFromAiRecommendation)
        }
    }
    
    // 데이터 변경 시 상위로 보존 (AI 모드가 아니고 편집 모드가 아닐 때만)
    LaunchedEffect(uiState.allScheduleItems, uiState.isEditMode) {
        if (uiState.allScheduleItems.isNotEmpty() && !uiState.isEditMode && !isFromAiRecommendation) {
            onDataPreserved(uiState.allScheduleItems)
        }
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
            viewModel.loadScheduleDetail(scheduleId, isFromAiRecommendation)
            onCustomPlanAdded()
        }
    }
    
    // 기차 추가 후 데이터 새로고침 - reloadTimestamp 변경 시마다 실행
    LaunchedEffect(reloadTimestamp) {
        if (reloadTimestamp > 0L && scheduleId.isNotEmpty()) {
            viewModel.loadScheduleDetail(scheduleId, isFromAiRecommendation)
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
        scrollOffset = scrollOffset,
        headerHeight = headerHeight,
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
            Log.d(TAG, "=== onDragStart ===")
            Log.d(TAG, "시작 인덱스: $startIndex")
            Log.d(TAG, "전체 아이템 수: ${uiState.scheduleItems.size}")
            Log.d(TAG, "현재 아이템들: ${uiState.scheduleItems.map { it.title }}")
            
            // 드래그 시작 시점의 상태 저장
            draggedIndex = startIndex
            targetIndex = startIndex
            dragOffset = Offset.Zero
            originalItemsOrder = uiState.scheduleItems.toList() // 원본 순서 보존
            
            Log.d(TAG, "드래그 상태 설정 완료: draggedIndex=$draggedIndex, targetIndex=$targetIndex")
            Log.d(TAG, "원본 순서 저장: ${originalItemsOrder.map { it.title }}")
        },
        onDragEnd = { fromIndex, _ ->
            Log.d(TAG, "=== onDragEnd ===")
            Log.d(TAG, "최종 from: $fromIndex, target: $targetIndex")
            Log.d(TAG, "최종 dragOffset: $dragOffset")
            Log.d(TAG, "원본 순서: ${originalItemsOrder.map { it.title }}")
            
            // 실제로 이동이 발생한 경우에만 moveItem 호출
            val shouldMove = fromIndex != targetIndex && 
                           fromIndex != -1 && 
                           targetIndex != -1 && 
                           fromIndex in 0 until originalItemsOrder.size && 
                           targetIndex in 0 until originalItemsOrder.size
                           
            Log.d(TAG, "이동 여부: $shouldMove")
            
            if (shouldMove) {
                Log.d(TAG, "*** 실제 이동 발생 - 원본 기준으로 moveItem 호출 ***")
                Log.d(TAG, "드롭 시점에만 실제 순서 변경")
                
                // 원본 리스트 기준으로 최종 이동 처리
                viewModel.moveItem(fromIndex, targetIndex)
            } else {
                Log.d(TAG, "이동 없음 - 아무 작업 안함")
                // 이동이 없으면 아무것도 하지 않음 (UI는 현재 상태 유지)
            }
            
            // 드래그 상태 초기화
            Log.d(TAG, "드래그 상태 초기화")
            draggedIndex = -1
            dragOffset = Offset.Zero
            targetIndex = -1
            originalItemsOrder = emptyList()
        },
        onDrag = { dragAmount ->
            Log.d(TAG, "=== onDrag 호출 ===")
            Log.d(TAG, "draggedIndex: $draggedIndex")
            Log.d(TAG, "dragAmount: $dragAmount")
            Log.d(TAG, "현재 dragOffset: $dragOffset")
            
            if (draggedIndex != -1) {
                dragOffset = dragOffset + dragAmount
                Log.d(TAG, "새로운 dragOffset: $dragOffset")
                
                with(density) {
                    val itemHeight = 120.dp.toPx()
                    
                    // 드래그 중에는 UI 업데이트만 하고 실제 순서 변경은 하지 않음
                    val totalOffset = dragOffset.y
                    val positionChangeCount = (totalOffset / itemHeight).toInt()
                    
                    // targetIndex는 원본 리스트 기준으로 계산 (드래그된 아이템 제거 고려)
                    var newTargetIndex = draggedIndex + positionChangeCount
                    
                    // 아래로 드래그할 때는 드래그된 아이템이 제거되므로 인덱스 조정 필요
                    if (newTargetIndex > draggedIndex) {
                        newTargetIndex = kotlin.math.min(newTargetIndex, originalItemsOrder.size - 1)
                    } else {
                        newTargetIndex = kotlin.math.max(newTargetIndex, 0)
                    }
                    
                    val clampedTargetIndex = newTargetIndex.coerceIn(0, originalItemsOrder.size - 1)
                    
                    Log.d(TAG, "totalOffset: $totalOffset, positionChangeCount: $positionChangeCount")
                    Log.d(TAG, "draggedIndex: $draggedIndex → newTargetIndex: $newTargetIndex")
                    Log.d(TAG, "clampedTargetIndex: $clampedTargetIndex")
                    Log.d(TAG, "현재 targetIndex: $targetIndex")
                    
                    // targetIndex가 변경될 때만 UI 업데이트
                    if (targetIndex != clampedTargetIndex) {
                        val previousTargetIndex = targetIndex
                        targetIndex = clampedTargetIndex
                        
                        Log.d(TAG, "*** targetIndex 변경: $previousTargetIndex → $targetIndex ***")
                        Log.d(TAG, "드래그 중이므로 UI만 업데이트")
                        
                        // 드래그 중에는 실제 데이터 변경 없이 드롭존만 표시
                    }
                }
            } else {
                Log.d(TAG, "draggedIndex가 -1이므로 드래그 처리하지 않음")
            }
        },
        onSelectDay = { dayIndex -> viewModel.selectDay(dayIndex) },
        onToggleMapExpanded = { viewModel.toggleMapExpanded() },
        onMarkerClick = { marker -> viewModel.selectMarker(marker.id, cameraPositionState) },
        onMapClick = { latLng -> viewModel.onMapClick(latLng) },
        onMapStateChange = { newState -> viewModel.updateMapState(newState) },
        onSelectTab = { tab -> viewModel.selectTab(tab) },
        onClearCompanionError = { viewModel.clearCompanionError() }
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
        onNavigateToPlaceDetail = { planId ->
            val placeId = viewModel.getPlaceIdFromPlanId(planId)
            if (placeId != null) {
                onNavigateToPlaceDetail(placeId)
            }
        },
        onBottomSheetDismiss = { 
            showBottomSheet = false
            selectedItem = null
        },
        onItemDelete = { item -> viewModel.deleteSingleItem(item.id) },
        onTimeUpdate = { planId, newTime -> viewModel.updatePlacePlanTime(planId, newTime.toString()) },
        onEditClick = { viewModel.toggleEditMode() },
        onSelectClick = { viewModel.onAiSelectionConfirmed(scheduleId) },
        onDeleteClick = { viewModel.deleteSelectedItems() },
        onEditCompleteClick = { viewModel.completeEditMode() },
        onToggleItemSelection = { itemId -> viewModel.toggleItemSelection(itemId) },
        onHideAddScheduleMenu = { viewModel.hideAddScheduleMenu() },
        onRecreateClick = { viewModel.recreateAiSchedule(scheduleId) }
    )
}


/**
 * 스케줄 상세 화면의 메인 콘텐츠 영역
 * 앱바, 로딩 화면, 지도, 일정 목록을 포함하는 전체 레이아웃 컨테이너
 * 
 * @param uiState 화면의 UI 상태 정보
 * @param cameraPositionState 지도 카메라 위치 상태
 * @param lazyListState 일정 목록 스크롤 상태
 * @param nestedScrollConnection 지도와 리스트 간 중첩 스크롤 연결
 * @param maxMapHeight 지도의 최대 높이
 * @param mapOffsetHeight 지도의 현재 오프셋 높이 (콜랩싱)
 * @param headerOffsetHeight 헤더의 현재 오프셋 높이 (콜랩싱)
 * @param draggedIndex 현재 드래그 중인 아이템의 인덱스
 * @param dragOffset 드래그 오프셋 거리
 * @param targetIndex 드래그 목표 위치 인덱스
 * @param onNavigateBack 뒤로 가기 클릭 콜백
 * @param onItemClick 일정 아이템 클릭 콜백
 * @param onToggleCompletion 아이템 완료 상태 토글 콜백
 * @param onToggleEditSelection 편집 모드에서 아이템 선택 토글 콜백
 * @param onDragStart 드래그 시작 콜백
 * @param onDragEnd 드래그 종료 콜백 (원래 위치, 새 위치)
 * @param onDrag 드래그 중 콜백 (드래그 오프셋)
 * @param onSelectDay 날짜 선택 콜백
 * @param onToggleMapExpanded 지도 확장/축소 토글 콜백
 * @param onMarkerClick 지도 마커 클릭 콜백
 * @param onMapClick 지도 클릭 콜백
 * @param onMapStateChange 지도 상태 변경 콜백
 */
@Composable
fun ScheduleDetailContent(
    uiState: ScheduleDetailUiState,
    cameraPositionState: CameraPositionState,
    lazyListState: LazyListState,
    nestedScrollConnection: NestedScrollConnection,
    maxMapHeight: Dp,
    scrollOffset: Dp,
    headerHeight: Dp,
    draggedIndex: Int,
    dragOffset: Offset,
    targetIndex: Int,
    onNavigateBack: () -> Unit,
    onItemClick: (ScheduleDetailItem) -> Unit,
    onToggleCompletion: (Long) -> Unit,
    onToggleEditSelection: (Long) -> Unit,
    onDragStart: (Int) -> Unit,
    onDragEnd: (Int, Int) -> Unit,
    onDrag: (Offset) -> Unit,
    onSelectDay: (Int) -> Unit,
    onToggleMapExpanded: () -> Unit,
    onMarkerClick: (TravelMarker) -> Unit,
    onMapClick: (LatLng) -> Unit,
    onMapStateChange: (MapState) -> Unit,
    onSelectTab: (ScheduleTab) -> Unit,
    onClearCompanionError: () -> Unit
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
            if (uiState.isLoading && !uiState.isFromAiRecommendation) {
                LoadingIndicator(color = primaryLight)
            } else {
                CollapsibleMapSection(
                    uiState = uiState,
                    cameraPositionState = cameraPositionState,
                    maxMapHeight = maxMapHeight,
                    scrollOffset = scrollOffset,
                    headerHeight = headerHeight,
                    onToggleMapExpanded = onToggleMapExpanded,
                    onMarkerClick = onMarkerClick,
                    onMapClick = onMapClick,
                    onMapStateChange = onMapStateChange,
                    onSelectDay = onSelectDay,
                    onSelectTab = onSelectTab
                )

                ScheduleItemListSection(
                    uiState = uiState,
                    lazyListState = lazyListState,
                    scrollOffset = scrollOffset,
                    maxMapHeight = maxMapHeight,
                    headerHeight = headerHeight,
                    draggedIndex = draggedIndex,
                    dragOffset = dragOffset,
                    targetIndex = targetIndex,
                    onItemClick = onItemClick,
                    onToggleCompletion = onToggleCompletion,
                    onToggleEditSelection = onToggleEditSelection,
                    onDragStart = onDragStart,
                    onDragEnd = onDragEnd,
                    onDrag = onDrag,
                    onClearCompanionError = onClearCompanionError
                )
            }
        }
    }
}

/**
 * 스크롤에 따라 콜랩싱되는 지도 섹션
 * 지도 컴포넌트와 날짜 선택 헤더를 포함하며, 스크롤 시 크기가 변경됨
 * 
 * @param uiState 화면의 UI 상태 정보
 * @param cameraPositionState 지도 카메라 위치 상태
 * @param maxMapHeight 지도의 최대 높이
 * @param mapOffsetHeight 지도의 현재 오프셋 높이 (스크롤에 따라 변경)
 * @param headerOffsetHeight 헤더의 현재 오프셋 높이 (스크롤에 따라 변경)
 * @param onToggleMapExpanded 지도 확장/축소 토글 콜백
 * @param onMarkerClick 지도 마커 클릭 콜백
 * @param onMapClick 지도 빈 영역 클릭 콜백
 * @param onMapStateChange 지도 상태 변경 콜백 (줌, 카메라 이동 등)
 * @param onSelectDay 날짜 선택 콜백
 */
@Composable
fun CollapsibleMapSection(
    uiState: ScheduleDetailUiState,
    cameraPositionState: CameraPositionState,
    maxMapHeight: Dp,
    scrollOffset: Dp,
    headerHeight: Dp,
    onToggleMapExpanded: () -> Unit,
    onMarkerClick: (TravelMarker) -> Unit,
    onMapClick: (LatLng) -> Unit,
    onMapStateChange: (MapState) -> Unit,
    onSelectDay: (Int) -> Unit,
    onSelectTab: (ScheduleTab) -> Unit
) {
    // 지도 (콜랩싱 효과 적용)
    val mapHeight = (maxMapHeight - scrollOffset).coerceAtLeast(0.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(mapHeight)
    ) {
        if (mapHeight > 0.dp) {
            TravelMapComponent(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onToggleMapExpanded() },
                markers = uiState.markers,
                routes = uiState.routes,
                mapState = uiState.mapState,
                cameraPositionState = cameraPositionState,
                shouldMaintainZoom = uiState.shouldMaintainZoom,
                onMarkerClick = onMarkerClick,
                onMapClick = onMapClick,
                onMapStateChange = onMapStateChange
            )
        }
    }

    // 날짜 선택기 (지도 바로 아래에 위치)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(2f) // 지도보다 위에 표시
    ) {
        DateSelectorHeader(
            currentDay = uiState.currentDayIndex + 1,
            totalDays = uiState.totalDays,
            startDate = uiState.startDate,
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

    // 탭 섹션 (날짜 선택기 바로 아래)
    ScheduleTabRow(
        currentTab = uiState.currentTab,
        onTabSelected = onSelectTab,
        modifier = Modifier
            .zIndex(1f)
            .padding(top = 12.dp)
    )
}

/**
 * 스케줄 아이템 목록을 표시하는 섹션
 * LazyColumn을 사용하여 현재 선택된 날짜의 일정 아이템들을 리스트로 표시
 * 드래그 앤 드롭, 편집 모드, 완료 체크 등의 기능 포함
 * 
 * @param uiState 화면의 UI 상태 정보
 * @param lazyListState 리스트 스크롤 상태
 * @param headerOffsetHeight 헤더 오프셋 높이 (스크롤 연동)
 * @param draggedIndex 현재 드래그 중인 아이템의 인덱스
 * @param dragOffset 드래그 오프셋 거리
 * @param targetIndex 드래그 목표 위치 인덱스
 * @param onItemClick 아이템 클릭 콜백 (Bottom Sheet 표시)
 * @param onToggleCompletion 아이템 완료 상태 토글 콜백
 * @param onToggleEditSelection 편집 모드에서 아이템 선택 토글 콜백
 * @param onDragStart 드래그 시작 콜백
 * @param onDragEnd 드래그 종료 콜백 (원래 인덱스, 새 인덱스)
 * @param onDrag 드래그 중 콜백 (오프셋 변화)
 */
@Composable
fun ScheduleItemListSection(
    uiState: ScheduleDetailUiState,
    lazyListState: LazyListState,
    scrollOffset: Dp,
    maxMapHeight: Dp,
    headerHeight: Dp,
    draggedIndex: Int,
    dragOffset: Offset,
    targetIndex: Int,
    onItemClick: (ScheduleDetailItem) -> Unit,
    onToggleCompletion: (Long) -> Unit,
    onToggleEditSelection: (Long) -> Unit,
    onDragStart: (Int) -> Unit,
    onDragEnd: (Int, Int) -> Unit,
    onDrag: (Offset) -> Unit,
    onClearCompanionError: () -> Unit
) {
    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        // SectionTitle을 LazyColumn 최상단에 추가
        item {
            // 탭에 따라 다른 데이터를 사용
            val currentItems = when (uiState.currentTab) {
                ScheduleTab.MY_TRAVEL -> uiState.scheduleItems
                ScheduleTab.COMPANION -> uiState.companionItems
            }
            
            val trainPlans = currentItems.filter { item ->
                item.type == ScheduleItemType.TRAIN && item.trainInfo != null
            }
            
            // KTX와 일반열차의 티켓/좌석 수를 계산
            val ktxCount = trainPlans.count { item ->
                item.trainInfo?.trainType?.contains("KTX") == true
            }
            val generalTrainCount = trainPlans.count { item ->
                item.trainInfo?.trainType?.contains("KTX") != true
            }
            
            SectionTitle(
                title = when (uiState.currentTab) {
                    ScheduleTab.MY_TRAVEL -> "Day${uiState.currentDayIndex + 1}"
                    ScheduleTab.COMPANION -> "동행 Day${uiState.currentDayIndex + 1}"
                },
                modifier = Modifier.padding(vertical = 8.dp),
                trailingContent = {
                    if (uiState.currentTab == ScheduleTab.MY_TRAVEL) {
                        TicketInfo(
                            ticketCount = ktxCount,
                            seatCount = generalTrainCount,
                            ticketType = "KTX",
                            seatType = "일반열차"
                        )
                    }
                }
            )
            
            // 동행 탭에서 로딩 중일 때 로딩 표시
            if (uiState.currentTab == ScheduleTab.COMPANION && uiState.isLoadingCompanion) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            // 동행 탭에서 에러가 있을 때 에러 메시지 표시
            if (uiState.currentTab == ScheduleTab.COMPANION) {
                ErrorMessage(
                    errorMessage = uiState.companionErrorMessage,
                    onErrorCleared = onClearCompanionError
                )
            }
        }

        // 일정 리스트 - 탭에 따라 다른 아이템 표시
        val currentItems = when (uiState.currentTab) {
            ScheduleTab.MY_TRAVEL -> uiState.scheduleItems
            ScheduleTab.COMPANION -> uiState.companionItems
        }
        
        itemsIndexed(
            items = currentItems,
            key = { _, item -> item.id } // 이제 헤더는 음수 ID를 사용하므로 충돌하지 않음
        ) { index, item ->
            if (item.type == ScheduleItemType.COMPANION_HEADER) {
                // 동행 그룹 헤더 렌더링 (마커 번호에 포함되지 않음)
                CompanionGroupHeader(
                    title = item.title,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            } else {
                // 일반 일정 아이템 렌더링
                Log.d(TAG, "UI 렌더링: ${item.title}, sequence=${item.sequence}, 표시할 index=${item.sequence}")
                ScheduleDetailItemCard(
                    item = item,
                    index = item.sequence, // API에서 받은 sequence를 그대로 사용 (이미 1부터 시작)
                    isSelected = uiState.selectedMarker?.id == item.id,
                    isLast = index == currentItems.size - 1,
                    // 동행 탭에서는 편집 모드 비활성화
                    isEditMode = if (uiState.currentTab == ScheduleTab.COMPANION) false else (uiState.isEditMode || uiState.isScheduleAdjustMode),
                    isSelectedForEdit = if (uiState.currentTab == ScheduleTab.COMPANION) false else uiState.selectedItemsForEdit.contains(item.id),
                    isDraggedItem = if (uiState.currentTab == ScheduleTab.COMPANION) false else draggedIndex == index,
                    dragOffset = if (uiState.currentTab == ScheduleTab.COMPANION) Offset.Zero else (if (draggedIndex == index) dragOffset else Offset.Zero),
                    isScheduleAdjustMode = if (uiState.currentTab == ScheduleTab.COMPANION) false else uiState.isScheduleAdjustMode,
                    selectedItemForAdjust = if (uiState.currentTab == ScheduleTab.COMPANION) null else uiState.selectedItemForAdjust,
                    targetIndex = if (uiState.currentTab == ScheduleTab.COMPANION) -1 else targetIndex,
                    draggedIndex = if (uiState.currentTab == ScheduleTab.COMPANION) -1 else draggedIndex,
                    onClick = { onItemClick(item) },
                    // 동행 탭에서는 완료 토글 비활성화
                    onToggleCompletion = { if (uiState.currentTab == ScheduleTab.MY_TRAVEL) onToggleCompletion(item.id) },
                    onToggleEditSelection = { if (uiState.currentTab == ScheduleTab.MY_TRAVEL) onToggleEditSelection(item.id) },
                    onDragStart = if (uiState.currentTab == ScheduleTab.MY_TRAVEL) onDragStart else { _ -> },
                    onDragEnd = if (uiState.currentTab == ScheduleTab.MY_TRAVEL) onDragEnd else { _, _ -> },
                    onDrag = if (uiState.currentTab == ScheduleTab.MY_TRAVEL) onDrag else { _ -> }
                )
            }
            // 헤더 아이템이 아니고 마지막 아이템이 아닌 경우에만 연결선 표시
            if (index < currentItems.size - 1 && item.type != ScheduleItemType.COMPANION_HEADER) {
                val nextItem = currentItems.getOrNull(index + 1)
                // 다음 아이템이 헤더가 아닌 경우에만 연결선 표시
                if (nextItem?.type != ScheduleItemType.COMPANION_HEADER) {
                    Box(
                        modifier = Modifier
                            .padding(start = 28.dp)
                            .width(2.dp)
                            .height(24.dp)
                            .background(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                    )
                }
            }

        }

        // 동행 탭에서 빈 상태 처리
        if (uiState.currentTab == ScheduleTab.COMPANION && currentItems.isEmpty() && !uiState.isLoadingCompanion) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.companionErrorMessage != null) {
                            Text(
                                text = "동행 일정을 불러올 수 없습니다",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = uiState.companionErrorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        } else {
                            Text(
                                text = "이 날에는 동행 일정이 없습니다",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "다른 날짜를 선택해보세요",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

/**
 * 스케줄 상세 화면의 오버레이 요소들을 관리하는 컴포넌트
 * 하단 액션 버튼들, 컨텍스트 메뉴, Bottom Sheet 등을 포함
 * 메인 콘텐츠 위에 떠있는 UI 요소들을 담당
 * 
 * @param uiState 화면의 UI 상태 정보
 * @param scheduleId 현재 스케줄 ID
 * @param showBottomSheet Bottom Sheet 표시 여부
 * @param selectedItem Bottom Sheet에 표시할 선택된 아이템
 * @param onNavigateToPlaceSearch 장소 검색 화면으로 이동 콜백
 * @param onNavigateToTrainPick 기차 선택 화면으로 이동 콜백
 * @param onNavigateToTrainChange 기차 변경 화면으로 이동 콜백
 * @param onNavigateToPlaceDetail 장소 상세 화면으로 이동 콜백
 * @param onBottomSheetDismiss Bottom Sheet 닫기 콜백
 * @param onItemDelete 아이템 삭제 콜백
 * @param onTimeUpdate 시간 업데이트 콜백 (planId, newTime)
 * @param onEditClick 편집 버튼 클릭 콜백
 * @param onSelectClick AI 선택 확정 버튼 클릭 콜백
 * @param onDeleteClick 선택된 아이템들 삭제 버튼 클릭 콜백
 * @param onEditCompleteClick 편집 완료 버튼 클릭 콜백
 * @param onToggleItemSelection 아이템 선택 토글 콜백
 * @param onAddScheduleClick 일정 추가 버튼 클릭 콜백
 * @param onScheduleAdjustClick 일정 조정 버튼 클릭 콜백
 * @param onMoveDayEarlier 이전 날짜로 이동 콜백
 * @param onMoveDayLater 다음 날짜로 이동 콜백
 * @param onHideAddScheduleMenu 일정 추가 메뉴 숨기기 콜백
 */
@Composable 
private fun ScheduleDetailOverlay(
    uiState: ScheduleDetailUiState,
    scheduleId: String,
    showBottomSheet: Boolean,
    selectedItem: ScheduleDetailItem?,
    onNavigateToPlaceSearch: () -> Unit,
    onNavigateToTrainPick: () -> Unit,
    onNavigateToTrainChange: () -> Unit,
    onNavigateToPlaceDetail: (Long) -> Unit,
    onBottomSheetDismiss: () -> Unit,
    onItemDelete: (ScheduleDetailItem) -> Unit,
    onTimeUpdate: (Long, String) -> Unit,
    onEditClick: () -> Unit,
    onSelectClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditCompleteClick: () -> Unit,
    onToggleItemSelection: (Long) -> Unit,
    onHideAddScheduleMenu: () -> Unit,
    onRecreateClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 하단 고정 버튼들 (내 여행 탭에서만 표시)
        if (uiState.currentTab == ScheduleTab.MY_TRAVEL) {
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
                onRecreateClick = onRecreateClick
            )
        }
        
        // 일정 추가 Context Menu (내 여행 탭에서만 표시)
        if (uiState.showAddScheduleMenu && uiState.currentTab == ScheduleTab.MY_TRAVEL) {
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

/**
 * 아이템 상세 정보를 표시하는 Bottom Sheet 관리자
 * 선택된 아이템 타입에 따라 적절한 Bottom Sheet를 표시
 * (기차 정보 Bottom Sheet 또는 장소 정보 Bottom Sheet)
 * 
 * @param showBottomSheet Bottom Sheet 표시 여부
 * @param selectedItem 상세 정보를 표시할 선택된 아이템
 * @param onDismiss Bottom Sheet 닫기 콜백
 * @param onNavigateToTrainChange 기차 변경 화면으로 이동 콜백
 * @param onNavigateToPlaceDetail 장소 상세 화면으로 이동 콜백
 * @param onItemDelete 아이템 삭제 콜백
 * @param onTimeUpdate 시간 업데이트 콜백 (planId, newTime)
 */
@Composable
private fun BottomSheetHandler(
    showBottomSheet: Boolean,
    selectedItem: ScheduleDetailItem?,
    onDismiss: () -> Unit,
    onNavigateToTrainChange: () -> Unit,
    onNavigateToPlaceDetail: (Long) -> Unit,
    onItemDelete: (ScheduleDetailItem) -> Unit,
    onTimeUpdate: (Long, String) -> Unit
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

/**
 * 동행 그룹 헤더 컴포넌트
 * 동행 탭에서 각 동행자별 일정 그룹의 제목을 표시
 * 
 * @param title 동행자 제목
 * @param modifier Modifier
 */
@Composable
private fun CompanionGroupHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 왼쪽 구분선
            Box(
                modifier = Modifier
                    .height(1.dp)
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            )
            
            // 제목 영역
            Surface(
                modifier = Modifier.padding(horizontal = 12.dp),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "동행",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(6.dp))
                    
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            // 오른쪽 구분선
            Box(
                modifier = Modifier
                    .height(1.dp)
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            )
        }
    }
}

