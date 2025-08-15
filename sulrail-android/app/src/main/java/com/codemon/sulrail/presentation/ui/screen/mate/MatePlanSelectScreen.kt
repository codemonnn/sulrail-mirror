package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.LoadingIndicator
import com.codemon.sulrail.presentation.ui.component.schedule.ScheduleDetailItemCard
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleItemType

enum class HighlightType {
    NONE,   // 선택되지 않음
    WEAK,   // 사이 플랜들 (약한 하이라이트)
    STRONG  // 시작/종료 플랜 (강한 하이라이트)
}

@Composable
fun MatePlanSelectScreen(
    onNavigateBack: () -> Unit = {},
    onPlanSelectionComplete: (startPlan: ScheduleDetailItem, endPlan: ScheduleDetailItem) -> Unit = { _, _ -> },
    viewModel: MatePlanSelectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    MatePlanSelectScreenContent(
        uiState = uiState,
        daySectionItems = viewModel.getDaySectionItems(),
        onNavigateBack = onNavigateBack,
        onPlanClick = { item -> viewModel.selectPlan(item) },
        onConfirmClick = {
            val startPlan = uiState.selectedStartPlan
            val endPlan = uiState.selectedEndPlan
            if (startPlan != null && endPlan != null) {
                onPlanSelectionComplete(startPlan, endPlan)
            }
        }
    )
}

@Composable
fun MatePlanSelectScreenContent(
    uiState: MatePlanSelectUiState,
    daySectionItems: List<DaySectionItem>,
    onNavigateBack: () -> Unit,
    onPlanClick: (ScheduleDetailItem) -> Unit,
    onConfirmClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        MatePlanSelectHeader(
            onNavigateBack = onNavigateBack
        )
        
        MatePlanSelectMainContent(
            modifier = Modifier.weight(1f),
            uiState = uiState,
            daySectionItems = daySectionItems,
            onPlanClick = onPlanClick
        )
        
        MatePlanSelectBottomBar(
            selectedStartPlan = uiState.selectedStartPlan,
            selectedEndPlan = uiState.selectedEndPlan,
            onConfirmClick = onConfirmClick
        )
    }
}

@Composable
private fun MatePlanSelectHeader(
    onNavigateBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        Color(0xFFB2CCFF)
                    )
                ),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        painter = painterResource(id = com.codemon.sulrail.R.drawable.ic_arrow_left_fill),
                        contentDescription = "뒤로가기",
                    )
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "동행 계획 범위 선택",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "공유할 계획의 시작과 끝을 선택해주세요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun MatePlanSelectMainContent(
    modifier: Modifier = Modifier,
    uiState: MatePlanSelectUiState,
    daySectionItems: List<DaySectionItem>,
    onPlanClick: (ScheduleDetailItem) -> Unit
) {
    Box(modifier = modifier) {
        when {
            uiState.isLoading -> {
                MatePlanSelectLoadingState()
            }
            else -> {
                MatePlanSelectPlanList(
                    uiState = uiState,
                    daySectionItems = daySectionItems,
                    onPlanClick = onPlanClick
                )
            }
        }
    }
}

@Composable
private fun MatePlanSelectLoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LoadingIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun MatePlanSelectPlanList(
    uiState: MatePlanSelectUiState,
    daySectionItems: List<DaySectionItem>,
    onPlanClick: (ScheduleDetailItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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
private fun MatePlanSelectBottomBar(
    selectedStartPlan: ScheduleDetailItem?,
    selectedEndPlan: ScheduleDetailItem?,
    onConfirmClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                        text = selectedStartPlan?.title?.let { title ->
                            if (title.length > 12) "${title.take(11)}..." else title
                        } ?: "선택되지 않음",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selectedStartPlan != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedStartPlan != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "종료 플랜",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = selectedEndPlan?.title?.let { title ->
                            if (title.length > 12) "${title.take(11)}..." else title
                        } ?: "선택되지 않음",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selectedEndPlan != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedEndPlan != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onConfirmClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedStartPlan != null && selectedEndPlan != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedStartPlan != null && selectedEndPlan != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "확인",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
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
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                    color = MaterialTheme.colorScheme.onSurface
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
                        HighlightType.STRONG
                    uiState.rangePlanIds.contains(item.id) -> 
                        HighlightType.WEAK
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
private fun PlanItemCard(
    item: ScheduleDetailItem,
    index: Int,
    highlightType: HighlightType,
    isLast: Boolean,
    onClick: () -> Unit
) {
    ScheduleDetailItemCard(
        item = item,
        index = index,
        isSelected = highlightType != HighlightType.NONE,
        isLast = isLast,
        onClick = onClick,
        onToggleCompletion = { }
    )
}

private object MatePlanSelectPreviewData {
    fun createSampleScheduleItems(): List<ScheduleDetailItem> {
        return listOf(
            ScheduleDetailItem(
                id = 1,
                title = "부산역",
                subtitle = "기차역",
                type = ScheduleItemType.TRAIN,
                time = "09:00",
                dayIndex = 0,
                sequence = 0
            ),
            ScheduleDetailItem(
                id = 2,
                title = "해운대 해수욕장",
                subtitle = "명소",
                type = ScheduleItemType.ATTRACTION,
                time = "10:30",
                address = "부산 해운대구 해운대해변로 264",
                dayIndex = 0,
                sequence = 1
            ),
            ScheduleDetailItem(
                id = 3,
                title = "더베이101", 
                subtitle = "쇼핑몰",
                type = ScheduleItemType.SHOP,
                time = "14:00",
                address = "부산 해운대구 해운대로 30",
                dayIndex = 0,
                sequence = 2
            ),
            ScheduleDetailItem(
                id = 4,
                title = "광안대교",
                subtitle = "명소", 
                type = ScheduleItemType.ATTRACTION,
                time = "09:00",
                address = "부산 수영구 광안대로",
                dayIndex = 1,
                sequence = 0
            ),
            ScheduleDetailItem(
                id = 5,
                title = "부산 국제시장",
                subtitle = "시장",
                type = ScheduleItemType.MARKET,
                time = "11:00", 
                address = "부산 중구 신창동4가 14-2",
                dayIndex = 1,
                sequence = 1
            ),
            ScheduleDetailItem(
                id = 6,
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

    fun createSampleDaySectionItems(): List<DaySectionItem> {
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
    
    fun createSampleUiState(
        isLoading: Boolean = false,
        selectedStartPlan: ScheduleDetailItem? = null,
        selectedEndPlan: ScheduleDetailItem? = null,
        rangePlanIds: Set<Long> = emptySet()
    ): MatePlanSelectUiState {
        return MatePlanSelectUiState(
            scheduleId = 1L,
            isLoading = isLoading,
            selectedStartPlan = selectedStartPlan,
            selectedEndPlan = selectedEndPlan,
            rangePlanIds = rangePlanIds
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MatePlanSelectScreenPreview() {
    SulrailTheme {
        MatePlanSelectScreenContent(
            uiState = MatePlanSelectPreviewData.createSampleUiState(
                selectedStartPlan = MatePlanSelectPreviewData.createSampleScheduleItems()[1],
                selectedEndPlan = MatePlanSelectPreviewData.createSampleScheduleItems()[4],
                rangePlanIds = setOf(2L, 3L, 4L, 5L)
            ),
            daySectionItems = MatePlanSelectPreviewData.createSampleDaySectionItems(),
            onNavigateBack = {},
            onPlanClick = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MatePlanSelectScreenLoadingPreview() {
    SulrailTheme {
        MatePlanSelectScreenContent(
            uiState = MatePlanSelectPreviewData.createSampleUiState(isLoading = true),
            daySectionItems = emptyList(),
            onNavigateBack = {},
            onPlanClick = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MatePlanSelectScreenEmptyPreview() {
    SulrailTheme {
        MatePlanSelectScreenContent(
            uiState = MatePlanSelectPreviewData.createSampleUiState(),
            daySectionItems = MatePlanSelectPreviewData.createSampleDaySectionItems(),
            onNavigateBack = {},
            onPlanClick = {},
            onConfirmClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DaySectionCardPreview() {
    val sampleDaySection = MatePlanSelectPreviewData.createSampleDaySectionItems()[0]
    val sampleUiState = MatePlanSelectPreviewData.createSampleUiState(
        selectedStartPlan = MatePlanSelectPreviewData.createSampleScheduleItems()[1]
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