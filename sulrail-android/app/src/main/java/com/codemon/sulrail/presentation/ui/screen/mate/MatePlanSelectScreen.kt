package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.presentation.ui.component.LoadingIndicator
import com.codemon.sulrail.presentation.ui.component.schedule.ScheduleDetailItemCard
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleItemType

enum class HighlightType {
    NONE,   // 선택되지 않음
    WEAK,   // 사이 플랜들 (약한 하이라이트)
    STRONG  // 시작/종료 플랜 (강한 하이라이트)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatePlanSelectScreen(
    onNavigateBack: () -> Unit = {},
    onPlanSelectionComplete: (startPlan: ScheduleDetailItem, endPlan: ScheduleDetailItem) -> Unit = { _, _ -> },
    viewModel: MatePlanSelectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ErrorMessage(
        errorMessage = uiState.errorMessage,
        onErrorCleared = { viewModel.clearError() }
    )

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "플랜 선택",
                onNavigationClick = onNavigateBack
            )
        },
        bottomBar = {
            if (uiState.selectedStartPlan != null && uiState.selectedEndPlan != null) {
                ConfirmButton(
                    onConfirmClick = {
                        val startPlan = uiState.selectedStartPlan
                        val endPlan = uiState.selectedEndPlan
                        if (startPlan != null && endPlan != null) {
                            onPlanSelectionComplete(startPlan, endPlan)
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(color = primaryLight)
                }
            }
            else -> {
                MatePlanSelectContent(
                    modifier = Modifier.padding(paddingValues),
                    uiState = uiState,
                    daySectionItems = viewModel.getDaySectionItems(),
                    onPlanClick = { item -> viewModel.selectPlan(item) }
                )
            }
        }
    }
}

@Composable
private fun MatePlanSelectContent(
    modifier: Modifier = Modifier,
    uiState: MatePlanSelectUiState,
    daySectionItems: List<DaySectionItem>,
    onPlanClick: (ScheduleDetailItem) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 선택 상태 안내
        item {
            SelectionGuideCard(
                selectedStartPlan = uiState.selectedStartPlan,
                selectedEndPlan = uiState.selectedEndPlan,
                selectedCount = uiState.selectedPlanIds.size
            )
        }

        // 날짜별 플랜 목록
        items(daySectionItems) { daySection ->
            DaySectionCard(
                daySection = daySection,
                uiState = uiState,
                onPlanClick = onPlanClick
            )
        }
    }
}

@Composable
private fun SelectionGuideCard(
    selectedStartPlan: ScheduleDetailItem?,
    selectedEndPlan: ScheduleDetailItem?,
    selectedCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = primaryLight.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = when {
                    selectedCount == 0 -> "공유할 계획의 시작과 끝을 선택해주세요"
                    selectedCount == 1 -> "한 개 더 선택해주세요"
                    selectedStartPlan != null && selectedEndPlan != null -> "시작과 종료 플랜이 선택되었습니다"
                    else -> "플랜을 선택해주세요"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = primaryLight
            )
            
            if (selectedCount >= 1) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "시작 플랜",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = selectedStartPlan?.title ?: "선택되지 않음",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selectedStartPlan != null) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedStartPlan != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "종료 플랜",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = selectedEndPlan?.title ?: "선택되지 않음",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selectedEndPlan != null) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedEndPlan != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DaySectionCard(
    daySection: DaySectionItem,
    uiState: MatePlanSelectUiState,
    onPlanClick: (ScheduleDetailItem) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 날짜 헤더
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Day ${daySection.dayIndex + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryLight
                )
                Text(
                    text = "${daySection.dateString} (${daySection.dayOfWeek})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 플랜 목록
            daySection.items.forEachIndexed { index, item ->
                val highlightType = when {
                    uiState.selectedStartPlan?.id == item.id || uiState.selectedEndPlan?.id == item.id -> 
                        HighlightType.STRONG // 시작/종료 플랜: 강한 하이라이트
                    uiState.rangePlanIds.contains(item.id) -> 
                        HighlightType.WEAK   // 사이 플랜들: 약한 하이라이트
                    else -> 
                        HighlightType.NONE   // 선택되지 않음
                }

                PlanItemCard(
                    item = item,
                    index = index,
                    highlightType = highlightType,
                    isLast = index == daySection.items.size - 1,
                    onClick = { onPlanClick(item) }
                )
                
                // 아이템 간 간격
                if (index < daySection.items.size - 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun ConfirmButton(
    onConfirmClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Button(
            onClick = onConfirmClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight
            )
        ) {
            Text(
                text = "확인",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PlanItemCard(
    item: ScheduleDetailItem,
    index: Int,
    highlightType: HighlightType,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when (highlightType) {
        HighlightType.STRONG -> primaryLight.copy(alpha = 0.1f)
        HighlightType.WEAK -> primaryLight.copy(alpha = 0.05f)
        HighlightType.NONE -> MaterialTheme.colorScheme.surface
    }
    
    val borderColor = when (highlightType) {
        HighlightType.STRONG -> primaryLight
        HighlightType.WEAK -> primaryLight.copy(alpha = 0.3f)
        HighlightType.NONE -> null
    }
    
    val borderWidth = when (highlightType) {
        HighlightType.STRONG -> 2.dp
        HighlightType.WEAK -> 1.dp
        HighlightType.NONE -> 0.dp
    }

    ScheduleDetailItemCard(
        item = item,
        index = index,
        isSelected = highlightType != HighlightType.NONE,
        isLast = isLast,
        onClick = onClick,
        onToggleCompletion = { }
    )
}

// Preview용 샘플 데이터
private fun createSampleScheduleItems(): List<ScheduleDetailItem> {
    return listOf(
        ScheduleDetailItem(
            id = "1",
            title = "부산역",
            subtitle = "기차역",
            type = ScheduleItemType.TRAIN,
            time = "09:00",
            dayIndex = 0,
            sequence = 0
        ),
        ScheduleDetailItem(
            id = "2", 
            title = "해운대 해수욕장",
            subtitle = "명소",
            type = ScheduleItemType.ATTRACTION,
            time = "10:30",
            address = "부산 해운대구 해운대해변로 264",
            dayIndex = 0,
            sequence = 1
        ),
        ScheduleDetailItem(
            id = "3",
            title = "더베이101", 
            subtitle = "쇼핑몰",
            type = ScheduleItemType.SHOP,
            time = "14:00",
            address = "부산 해운대구 해운대로 30",
            dayIndex = 0,
            sequence = 2
        ),
        ScheduleDetailItem(
            id = "4",
            title = "광안대교",
            subtitle = "명소", 
            type = ScheduleItemType.ATTRACTION,
            time = "09:00",
            address = "부산 수영구 광안대로",
            dayIndex = 1,
            sequence = 0
        ),
        ScheduleDetailItem(
            id = "5",
            title = "부산 국제시장",
            subtitle = "시장",
            type = ScheduleItemType.MARKET,
            time = "11:00", 
            address = "부산 중구 신창동4가 14-2",
            dayIndex = 1,
            sequence = 1
        ),
        ScheduleDetailItem(
            id = "6",
            title = "부산역 호텔",
            subtitle = "숙박",
            type = ScheduleItemType.ACCOMMODATION,
            time = "18:00",
            address = "부산 동구 중앙대로 206",
            dayIndex = 1,
            sequence = 2
        )
    )
}

private fun createSampleDaySectionItems(): List<DaySectionItem> {
    val sampleItems = createSampleScheduleItems()
    val itemsByDay = sampleItems.groupBy { it.dayIndex }
    
    return itemsByDay.toSortedMap().map { (dayIndex, items) ->
        DaySectionItem(
            dayIndex = dayIndex,
            dateString = if (dayIndex == 0) "12월 23일" else "12월 24일",
            dayOfWeek = if (dayIndex == 0) "월요일" else "화요일",
            items = items.sortedBy { it.sequence }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MatePlanSelectScreenPreview() {
    val sampleUiState = MatePlanSelectUiState(
        scheduleId = 1L,
        scheduleTitle = "부산 여행 2박 3일",
        startDate = "2024.12.23",
        endDate = "2024.12.25", 
        totalDays = 3,
        allScheduleItems = createSampleScheduleItems(),
        selectedPlanIds = listOf("2", "5"),
        selectedStartPlan = createSampleScheduleItems()[1],
        selectedEndPlan = createSampleScheduleItems()[4],
        rangePlanIds = setOf("2", "3", "4", "5")
    )
    
    val sampleDayItems = createSampleDaySectionItems()
    
    SulrailTheme {
        Scaffold(
            topBar = {
                CenterAlignedAppBar(
                    title = "플랜 선택",
                    onNavigationClick = {}
                )
            },
            bottomBar = {
                ConfirmButton(
                    onConfirmClick = {}
                )
            }
        ) { paddingValues ->
            MatePlanSelectContent(
                modifier = Modifier.padding(paddingValues),
                uiState = sampleUiState,
                daySectionItems = sampleDayItems,
                onPlanClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SelectionGuideCardPreview() {
    val sampleStartPlan = createSampleScheduleItems()[1]
    
    SulrailTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SelectionGuideCard(
                selectedStartPlan = null,
                selectedEndPlan = null,
                selectedCount = 0
            )
            
            SelectionGuideCard(
                selectedStartPlan = sampleStartPlan,
                selectedEndPlan = null,
                selectedCount = 1
            )
            
            SelectionGuideCard(
                selectedStartPlan = sampleStartPlan,
                selectedEndPlan = createSampleScheduleItems()[4],
                selectedCount = 2
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DaySectionCardPreview() {
    val sampleDaySection = createSampleDaySectionItems()[0]
    val sampleUiState = MatePlanSelectUiState(
        scheduleId = 1L,
        selectedPlanIds = listOf("2"),
        selectedStartPlan = null,
        selectedEndPlan = null,
        rangePlanIds = emptySet()
    )
    
    SulrailTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            DaySectionCard(
                daySection = sampleDaySection,
                uiState = sampleUiState,
                onPlanClick = {}
            )
        }
    }
}