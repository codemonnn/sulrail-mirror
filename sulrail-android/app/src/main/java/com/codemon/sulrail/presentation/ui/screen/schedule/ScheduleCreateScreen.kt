package com.codemon.sulrail.presentation.ui.screen.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.Region
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.CustomDatePickerModal
import com.codemon.sulrail.presentation.ui.component.DateRange
import com.codemon.sulrail.presentation.ui.component.InputCard
import com.codemon.sulrail.presentation.ui.component.Loading
import com.codemon.sulrail.presentation.ui.component.SectionTitle
import com.codemon.sulrail.presentation.ui.component.RegionSelectionModal
import com.codemon.sulrail.presentation.theme.SulrailTheme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleCreateScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAiGeneration: () -> Unit = {},
    onNavigateToScheduleDetail: (String, String) -> Unit = { _, _ -> },
    isAiRecommendationMode: Boolean = false,
    viewModel: ScheduleCreateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showDepartureRegionModal by remember { mutableStateOf(false) }
    var showArrivalRegionModal by remember { mutableStateOf(false) }
    var showTravelRegionModal by remember { mutableStateOf(false) }

    LaunchedEffect(isAiRecommendationMode) {
        viewModel.setAiRecommendationMode(isAiRecommendationMode)
    }

    // 에러 메시지 처리
    uiState.errorMessage?.let { errorMessage ->
        LaunchedEffect(errorMessage) {
            // 스낵바나 토스트로 에러 메시지 표시
            viewModel.clearErrorMessage()
        }
    }

    // 일정 생성 성공 시 ScheduleDetailScreen으로 이동
    LaunchedEffect(uiState.isScheduleCreated) {
        if (uiState.isScheduleCreated && uiState.createdScheduleId != null) {
            onNavigateToScheduleDetail(uiState.createdScheduleId.toString(), uiState.title)
            viewModel.resetScheduleCreatedFlag()
        }
    }

    if (uiState.isLoading) {
        Loading()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 상단 앱바
        CenterAlignedAppBar(
            title = "일정 생성하기",
            onNavigationClick = onNavigateBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 여행 제목 섹션
            item {
                TitleSection(
                    title = uiState.title,
                    onTitleChange = viewModel::updateTitle
                )
            }

            // 여행 기간 섹션
            item {
                TravelPeriodSection(
                    startDate = uiState.startDate,
                    endDate = uiState.endDate,
                    onStartDateClick = { showStartDatePicker = true },
                    onEndDateClick = { showEndDatePicker = true }
                )
            }

            // 출발지/도착지 선택 섹션
            item {
                StationSelectionSection(
                    departureRegion = uiState.departureRegion,
                    arrivalRegion = uiState.arrivalRegion,
                    onDepartureRegionClick = { showDepartureRegionModal = true },
                    onArrivalRegionClick = { showArrivalRegionModal = true }
                )
            }

            // AI 추천 모드일 때만 표시되는 섹션들
            if (isAiRecommendationMode) {
                // 여행 지역 섹션
                item {
                    TravelRegionSection(
                        selectedRegions = uiState.selectedRegions,
                        onAddRegionClick = { showTravelRegionModal = true }
                    )
                }

                // 선호하는 테마 섹션
                item {
                    PreferredThemeSection(
                        selectedThemes = uiState.selectedThemes,
                        onThemeToggle = viewModel::toggleThemeSelection
                    )
                }

                // 누구와 함께 하시나요? 섹션
                item {
                    CompanionSection(
                        selectedCompanionType = uiState.selectedCompanionType,
                        onCompanionTypeUpdate = viewModel::updateCompanionType
                    )
                }

                // 일정 스타일 섹션
                item {
                    TravelStyleSection(
                        selectedTravelStyle = uiState.selectedTravelStyle,
                        onTravelStyleUpdate = viewModel::updateTravelStyle
                    )
                }
            }

            // 생성 버튼
            item {
                Button(
                    onClick = viewModel::createSchedule,
                    enabled = uiState.isCreateButtonEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "여행 일정 생성하기",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    // 날짜 선택 다이얼로그
    if (showStartDatePicker) {
        CustomDatePickerModal(
            isVisible = true,
            onDismiss = { showStartDatePicker = false },
            onDateRangeSelected = { dateRange ->
                dateRange.startDate?.let { viewModel.updateStartDate(it) }
                showStartDatePicker = false
            },
            selectedDateRange = DateRange(startDate = uiState.startDate)
        )
    }

    if (showEndDatePicker) {
        CustomDatePickerModal(
            isVisible = true,
            onDismiss = { showEndDatePicker = false },
            onDateRangeSelected = { dateRange ->
                dateRange.startDate?.let { viewModel.updateEndDate(it) }
                showEndDatePicker = false
            },
            selectedDateRange = DateRange(startDate = uiState.endDate)
        )
    }

    // 출발지 선택 모달
    RegionSelectionModal(
        isVisible = showDepartureRegionModal,
        onDismiss = { showDepartureRegionModal = false },
        onRegionSelected = { region ->
            viewModel.updateDepartureRegion(region)
            showDepartureRegionModal = false
        },
        availableRegions = viewModel.getAvailableRegions(),
        title = "출발지 선택",
        selectedRegion = uiState.departureRegion
    )

    // 도착지 선택 모달
    RegionSelectionModal(
        isVisible = showArrivalRegionModal,
        onDismiss = { showArrivalRegionModal = false },
        onRegionSelected = { region ->
            viewModel.updateArrivalRegion(region)
            showArrivalRegionModal = false
        },
        availableRegions = viewModel.getAvailableRegions(),
        title = "도착지 선택",
        selectedRegion = uiState.arrivalRegion
    )

    // 여행 지역 선택 모달
    RegionSelectionModal(
        isVisible = showTravelRegionModal,
        onDismiss = { showTravelRegionModal = false },
        onRegionSelected = { region ->
            viewModel.toggleRegionSelection(region)
            showTravelRegionModal = false
        },
        availableRegions = viewModel.getAvailableRegions(),
        title = "여행 지역 선택"
    )
}


@Composable
private fun TitleSection(
    title: String,
    onTitleChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("여행 제목")

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("여행 제목을 입력해주세요") },
            singleLine = true
        )
    }
}

@Composable
private fun TravelPeriodSection(
    startDate: LocalDate?,
    endDate: LocalDate?,
    onStartDateClick: () -> Unit,
    onEndDateClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("여행 기간")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 출발일
            DatePickerCard(
                label = "출발일",
                selectedDate = startDate,
                onClick = onStartDateClick,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            // 도착일
            DatePickerCard(
                label = "도착일",
                selectedDate = endDate,
                onClick = onEndDateClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DatePickerCard(
    label: String,
    selectedDate: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selectedDate?.let {
                "${it.monthValue}월 ${it.dayOfMonth}일"
            } ?: "날짜 선택",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = if (selectedDate != null) Color.Black else Color.Gray
        )
    }
}

@Composable
private fun StationSelectionSection(
    departureRegion: Region?,
    arrivalRegion: Region?,
    onDepartureRegionClick: () -> Unit,
    onArrivalRegionClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("출발지 / 도착지")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 출발지
            RegionPickerCard(
                label = "출발지",
                selectedRegion = departureRegion,
                onClick = onDepartureRegionClick,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            // 도착지
            RegionPickerCard(
                label = "최종 도착지",
                selectedRegion = arrivalRegion,
                onClick = onArrivalRegionClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RegionPickerCard(
    label: String,
    selectedRegion: Region?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selectedRegion?.sdName ?: "지역 선택",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = if (selectedRegion != null) Color.Black else Color.Gray
        )
        
        // 시군구 정보도 표시 (있는 경우)
        if (selectedRegion?.sggName?.isNotBlank() == true) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = selectedRegion.sggName,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun TravelRegionSection(
    selectedRegions: List<Region>,
    onAddRegionClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("여행 지역")
            TextButton(
                onClick = onAddRegionClick
            ) {
                Text(
                    text = "추가",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // 선택된 지역들을 RegionChip으로 표시
        if (selectedRegions.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedRegions) { region ->
                    RegionChip(
                        region = region,
                        isSelected = true,
                        onClick = { /* 이미 선택된 항목이므로 클릭 시 추가 기능이 필요하면 나중에 구현 */ }
                    )
                }
            }
        } else {
            // 지역이 선택되지 않은 경우 안내 텍스트 표시
            Text(
                text = "여행하고 싶은 지역을 추가해주세요",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun RegionChip(
    region: Region,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // 특별시/광역시가 아닌 경우 시군구명을 표시, 특별시/광역시인 경우 시도명을 표시
    val displayText = if (region.sggName.isNotBlank() && 
        !region.sdName.contains("특별시") && 
        !region.sdName.contains("광역시") && 
        !region.sdName.contains("특별자치시") &&
        !region.sdName.contains("특별자치도")) {
        region.sggName
    } else {
        region.sdName
    }
    
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Text(
            text = displayText,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun PreferredThemeSection(
    selectedThemes: List<TravelTheme>,
    onThemeToggle: (TravelTheme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("선호하는 테마")

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(TravelTheme.values()) { theme ->
                ThemeCard(
                    theme = theme,
                    isSelected = selectedThemes.contains(theme),
                    onClick = { onThemeToggle(theme) }
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(
    theme: TravelTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(
                1.dp,
                if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                RoundedCornerShape(12.dp)
            )
            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.White)
            .clickable { onClick() }
            .padding(16.dp)
            .width(80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = theme.icon,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = theme.displayName,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black
        )
    }
}

@Composable
private fun CompanionSection(
    selectedCompanionType: CompanionType,
    onCompanionTypeUpdate: (CompanionType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("누구와 함께하시나요?")

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CompanionType.values()) { companionType ->
                CompanionChip(
                    companionType = companionType,
                    isSelected = selectedCompanionType == companionType,
                    onClick = { onCompanionTypeUpdate(companionType) }
                )
            }
        }
    }
}

@Composable
private fun CompanionChip(
    companionType: CompanionType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Text(
            text = companionType.displayName,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun TravelStyleSection(
    selectedTravelStyle: TravelStyle,
    onTravelStyleUpdate: (TravelStyle) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("일정 스타일")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TravelStyle.values().forEach { style ->
                TravelStyleCard(
                    style = style,
                    isSelected = selectedTravelStyle == style,
                    onClick = { onTravelStyleUpdate(style) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TravelStyleCard(
    style: TravelStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                2.dp,
                if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                RoundedCornerShape(16.dp)
            )
            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.White)
            .clickable { onClick() }
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = style.icon,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = style.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = style.description,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ScheduleCreateScreenPreview() {
    SulrailTheme {
        ScheduleCreateScreenContent(
            uiState = ScheduleCreateUiState(
                title = "제주도 힐링 여행",
                startDate = LocalDate.of(2024, 12, 15),
                endDate = LocalDate.of(2024, 12, 18),
                departureRegion = Region(1L, "서울특별시", "강남구", "", "11680"),
                arrivalRegion = Region(8L, "제주특별자치도", "제주시", "", "50110"),
                selectedRegions = listOf(
                    Region(1L, "제주특별자치도", "제주시", "", "50110"),
                    Region(2L, "제주특별자치도", "서귀포시", "", "50130")
                ),
                selectedThemes = listOf(TravelTheme.NATURE_HEALING, TravelTheme.PHOTO_SPOT),
                selectedCompanionType = CompanionType.COUPLE,
                selectedTravelStyle = TravelStyle.SLOW,
                isCreateButtonEnabled = true
            ),
            availableRegions = listOf(
                Region(1L, "제주특별자치도", "제주시", "", "50110"),
                Region(2L, "제주특별자치도", "서귀포시", "", "50130"),
                Region(3L, "부산광역시", "해운대구", "", "26440"),
                Region(4L, "강원도", "춘천시", "", "51110")
            ),
            onNavigateBack = {},
            onTitleChange = {},
            onStartDateClick = {},
            onEndDateClick = {},
            onRegionToggle = {},
            onThemeToggle = {},
            onCompanionTypeUpdate = {},
            onTravelStyleUpdate = {},
            onCreateSchedule = {}
        )
    }
}

@Composable
private fun ScheduleCreateScreenContent(
    uiState: ScheduleCreateUiState,
    availableRegions: List<Region>,
    onNavigateBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onStartDateClick: () -> Unit,
    onEndDateClick: () -> Unit,
    onRegionToggle: (Region) -> Unit,
    onThemeToggle: (TravelTheme) -> Unit,
    onCompanionTypeUpdate: (CompanionType) -> Unit,
    onTravelStyleUpdate: (TravelStyle) -> Unit,
    onCreateSchedule: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 앱바
        CenterAlignedAppBar(
            title = "일정 생성하기",
            onNavigationClick = onNavigateBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(vertical = 20.dp)
        ) {
            // 여행 제목 섹션
            item {
                TitleSection(
                    title = uiState.title,
                    onTitleChange = onTitleChange
                )
            }

            // 여행 기간 섹션
            item {
                TravelPeriodSection(
                    startDate = uiState.startDate,
                    endDate = uiState.endDate,
                    onStartDateClick = onStartDateClick,
                    onEndDateClick = onEndDateClick
                )
            }

            // 여행 지역 섹션
            item {
                TravelRegionSection(
                    selectedRegions = uiState.selectedRegions,
                    onAddRegionClick = {}
                )
            }

            // 선호하는 테마 섹션
            item {
                PreferredThemeSection(
                    selectedThemes = uiState.selectedThemes,
                    onThemeToggle = onThemeToggle
                )
            }

            // 누구와 함께 하시나요? 섹션
            item {
                CompanionSection(
                    selectedCompanionType = uiState.selectedCompanionType,
                    onCompanionTypeUpdate = onCompanionTypeUpdate
                )
            }

            // 일정 스타일 섹션
            item {
                TravelStyleSection(
                    selectedTravelStyle = uiState.selectedTravelStyle,
                    onTravelStyleUpdate = onTravelStyleUpdate
                )
            }

            // 생성 버튼
            item {
                Button(
                    onClick = onCreateSchedule,
                    enabled = uiState.isCreateButtonEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "여행 일정 생성하기",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}