package com.codemon.sulrail.presentation.ui.screen.schedule

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codemon.sulrail.domain.entity.Region
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.CustomDatePickerModal
import com.codemon.sulrail.presentation.ui.component.DateRange
import com.codemon.sulrail.presentation.ui.component.Loading
import com.codemon.sulrail.presentation.ui.component.LoadingAi
import com.codemon.sulrail.presentation.ui.component.LoadingAi2
import com.codemon.sulrail.presentation.ui.component.RegionSelectionModal
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleCreateScreen(
    onNavigateBack: () -> Unit,
    onNavigateToScheduleDetail: (String, String) -> Unit = { _, _ -> },
    isAiRecommendationMode: Boolean = false,
    viewModel: ScheduleCreateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentStep by remember { mutableIntStateOf(0) }
    var showStepAnimation by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showDepartureRegionModal by remember { mutableStateOf(false) }
    var showArrivalRegionModal by remember { mutableStateOf(false) }
    var showTravelRegionModal by remember { mutableStateOf(false) }

    // 단계별 정의 (AI 모드에 따라 다름)
    val steps = if (isAiRecommendationMode) {
        listOf(
            ScheduleStep("title", "여행 제목", "✏️", "멋진 여행의 시작이에요!"),
            ScheduleStep("dates", "여행 기간", "📅", "언제 떠나시나요?"),
            ScheduleStep("stations", "출발지/도착지", "🚂", "어디서 출발하시나요?"),
            ScheduleStep("regions", "여행 지역", "🗺️", "어떤 지역을 여행하시나요?"),
            ScheduleStep("themes", "선호 테마", "🎨", "어떤 테마를 좋아하시나요?"),
            ScheduleStep("companion", "동행자", "👥", "누구와 함께하시나요?"),
            ScheduleStep("style", "여행 스타일", "⚡", "어떤 여행 스타일이신가요?")
        )
    } else {
        // 직접 일정 생성 모드일 때는 기본 정보만 (출발지/도착지 제거)
        listOf(
            ScheduleStep("title", "여행 제목", "✏️", "멋진 여행의 시작이에요!"),
            ScheduleStep("dates", "여행 기간", "📅", "언제 떠나시나요?")
        )
    }

    LaunchedEffect(isAiRecommendationMode) {
        viewModel.setAiRecommendationMode(isAiRecommendationMode)
    }

    // 에러 메시지 처리
    uiState.errorMessage?.let { errorMessage ->
        LaunchedEffect(errorMessage) {
            viewModel.clearErrorMessage()
        }
    }

    // 일정 생성 성공 시 이동
    LaunchedEffect(uiState.isScheduleCreated) {
        if (uiState.isScheduleCreated && uiState.createdScheduleId != null) {
            onNavigateToScheduleDetail(uiState.createdScheduleId.toString(), uiState.title)
            viewModel.resetScheduleCreatedFlag()
        }
    }

    if (uiState.isLoading) {
        LoadingAi()
//        LoadingAi2()
        return
    }

    // 단계 완료 여부 확인
    fun isStepComplete(): Boolean {
        return when (steps[currentStep].id) {
            "title" -> uiState.title.isNotBlank()
            "dates" -> uiState.startDate != null && uiState.endDate != null && uiState.isValidPeriod
            "stations" -> uiState.departureRegion != null && uiState.arrivalRegion != null
            "regions" -> uiState.selectedRegions.isNotEmpty()
            "themes" -> uiState.selectedThemes.isNotEmpty()
            "companion" -> true // 기본값이 있으므로 항상 완료
            "style" -> true // 기본값이 있으므로 항상 완료
            else -> false
        }
    }

    // 다음 단계로 이동
    suspend fun nextStep() {
        if (currentStep < steps.size - 1) {
            showStepAnimation = true
            delay(300)
            currentStep++
            showStepAnimation = false
        } else {
            viewModel.createSchedule()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF8FAFC),
                        Color.White
                    )
                )
            )
    ) {
        // 상단 앱바
        CenterAlignedAppBar(
            title = if (isAiRecommendationMode) "AI 일정 생성하기" else "일정 생성하기",
            onNavigationClick = {
                if (currentStep > 0) {
                    currentStep--
                } else {
                    onNavigateBack()
                }
            }
        )

        // 진행률 표시
        ProgressIndicator(
            current = currentStep,
            total = steps.size,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        // 메인 콘텐츠
        Box(
            modifier = Modifier.weight(1f)
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(300)
                    ) togetherWith slideOutHorizontally(
                        targetOffsetX = { -it },
                        animationSpec = tween(300)
                    )
                },
                label = "step_transition"
            ) { step ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item {
                        StepContent(
                            step = steps[step],
                            uiState = uiState,
                            viewModel = viewModel,
                            showAnimation = showStepAnimation,
                            isAiRecommendationMode = isAiRecommendationMode
                        )
                    }
                }
            }
        }

        // 하단 버튼과 단계 표시
        Column {
            // 단계 표시 점들
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                steps.forEachIndexed { index, _ ->
                    StepDot(
                        isActive = index == currentStep,
                        isCompleted = index < currentStep,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            // 다음 버튼
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                val coroutineScope = rememberCoroutineScope()

                Button(
                    onClick = {
                        coroutineScope.launch {
                            nextStep()
                        }
                    },
                    enabled = isStepComplete(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isStepComplete()) {
                            if (currentStep == steps.size - 1) {
                                Color(0xFF10B981) // 초록색 (완료)
                            } else {
                                Color(0xFF06B6D4) // 청록색 (다음)
                            }
                        } else {
                            Color(0xFFE5E7EB)
                        },
                        contentColor = if (isStepComplete()) Color.White else Color(0xFF9CA3AF)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (currentStep == steps.size - 1) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isAiRecommendationMode) "AI 일정 생성하기" else "여행 일정 생성하기",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                "다음",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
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
        title = "여행 지역 선택")

}

@Composable
private fun ProgressIndicator(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (current + 1).toFloat() / total.toFloat(),
        animationSpec = tween(durationMillis = 500)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(
                Color(0xFFE5E7EB),
                RoundedCornerShape(3.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF06B6D4),
                            Color(0xFF3B82F6)
                        )
                    ),
                    RoundedCornerShape(3.dp)
                )
        )
    }
}

@Composable
private fun StepDot(
    isActive: Boolean,
    isCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    val size by animateDpAsState(
        targetValue = if (isActive) 24.dp else 8.dp,
        animationSpec = tween(300)
    )

    val color by animateColorAsState(
        targetValue = when {
            isCompleted -> Color(0xFF10B981)
            isActive -> Color(0xFF06B6D4)
            else -> Color(0xFFE5E7EB)
        },
        animationSpec = tween(300)
    )

    Box(
        modifier = modifier
            .size(size, 8.dp)
            .background(color, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun StepContent(
    step: ScheduleStep,
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel,
    showAnimation: Boolean,
    isAiRecommendationMode: Boolean = true
) {
    val scale by animateFloatAsState(
        targetValue = if (showAnimation) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Column(
        modifier = Modifier
            .scale(scale)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 단계 헤더
        StepHeader(step = step)

        Spacer(modifier = Modifier.height(32.dp))

        // 단계별 콘텐츠
        when (step.id) {
            "title" -> TitleStepContent(uiState, viewModel)
            "dates" -> DatesStepContent(uiState, viewModel)
            "stations" -> StationsStepContent(uiState, viewModel)
            "regions" -> if (isAiRecommendationMode) RegionsStepContent(uiState, viewModel) else Unit
            "themes" -> if (isAiRecommendationMode) ThemesStepContent(uiState, viewModel) else Unit
            "companion" -> if (isAiRecommendationMode) CompanionStepContent(uiState, viewModel) else Unit
            "style" -> if (isAiRecommendationMode) StyleStepContent(uiState, viewModel) else Unit
        }
    }
}

@Composable
private fun StepHeader(step: ScheduleStep) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 애니메이션 이모지
        val infiniteTransition = rememberInfiniteTransition()
        val animationValue by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000),
                repeatMode = RepeatMode.Reverse
            )
        )

        Text(
            text = step.emoji,
            fontSize = 64.sp,
            modifier = Modifier.scale(1f + animationValue * 0.1f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = step.title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = step.description,
            fontSize = 16.sp,
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center
        )
    }
}

// 각 단계별 콘텐츠 컴포저블들은 기존 코드를 재사용하되 토스 스타일로 수정

@Composable
private fun TitleStepContent(
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel
) {
    OutlinedTextField(
        value = uiState.title,
        onValueChange = viewModel::updateTitle,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                "예: 부산 맛집 탐방 여행",
                color = Color(0xFF9CA3AF)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF06B6D4),
            unfocusedBorderColor = Color(0xFFE5E7EB)
        )
    )
}

@Composable
private fun DatesStepContent(
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel
) {
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DateCard(
            label = "출발일",
            date = uiState.startDate,
            onClick = { showStartDatePicker = true },
            modifier = Modifier.weight(1f)
        )

        DateCard(
            label = "도착일",
            date = uiState.endDate,
            onClick = { showEndDatePicker = true },
            modifier = Modifier.weight(1f)
        )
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
}

@Composable
private fun DateCard(
    label: String,
    date: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF8FAFC)
        ),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "달력",
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = label,
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = date?.let {
                    "${it.monthValue}월 ${it.dayOfMonth}일"
                } ?: "날짜 선택",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (date != null) Color(0xFF1F2937) else Color(0xFF9CA3AF)
            )
        }
    }
}

data class ScheduleStep(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String
)

@Composable
private fun StationsStepContent(
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel
) {
    var showDepartureRegionModal by remember { mutableStateOf(false) }
    var showArrivalRegionModal by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        // 출발지 선택
        StationSelectionSection(
            title = "출발지",
            selectedRegion = uiState.departureRegion,
            onRegionClick = { showDepartureRegionModal = true },
            availableRegions = viewModel.getAvailableRegions().take(4)
        )

        // 도착지 선택
        StationSelectionSection(
            title = "도착지",
            selectedRegion = uiState.arrivalRegion,
            onRegionClick = { showArrivalRegionModal = true },
            availableRegions = viewModel.getAvailableRegions().take(4)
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
}

@Composable
private fun StationSelectionSection(
    title: String,
    selectedRegion: Region?,
    onRegionClick: () -> Unit,
    availableRegions: List<Region>
) {
    Column {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF374151),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onRegionClick() },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedRegion != null) {
                    Color(0xFFECFDF5)
                } else {
                    Color.White
                }
            ),
            border = BorderStroke(
                1.dp,
                if (selectedRegion != null) Color(0xFF10B981) else Color(0xFFE5E7EB)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedRegion?.sdName ?: "지역 선택",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedRegion != null) Color(0xFF065F46) else Color(0xFF9CA3AF)
                    )

                    if (selectedRegion?.sggName?.isNotBlank() == true) {
                        Text(
                            text = selectedRegion.sggName,
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF)
                )
            }
        }
    }
}

@Composable
private fun RegionChip(
    region: Region,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                Color(0xFFECFDF5)
            } else {
                Color.White
            }
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) Color(0xFF10B981) else Color(0xFFE5E7EB)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🚂",
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = region.sdName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) Color(0xFF065F46) else Color(0xFF374151)
            )

            if (region.sggName.isNotBlank()) {
                Text(
                    text = region.sggName,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}

// 나머지 단계들도 비슷한 패턴으로 구현
@Composable
private fun RegionsStepContent(
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel
) {
    var showTravelRegionModal by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 추가 버튼
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "여행하고 싶은 지역을 추가해주세요",
                fontSize = 16.sp,
                color = Color(0xFF6B7280)
            )

            TextButton(
                onClick = { showTravelRegionModal = true },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF06B6D4)
                )
            ) {
                Text("추가")
            }
        }

        // 선택된 지역들 표시
        if (uiState.selectedRegions.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.selectedRegions) { region ->
                    RegionTag(
                        region = region,
                        onRemove = { viewModel.toggleRegionSelection(region) }
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF9FAFB)
                ),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AddLocation,
                        contentDescription = "지도",
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "아직 선택된 지역이 없어요",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF374151)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "위의 '추가' 버튼을 눌러 여행지를 선택해주세요",
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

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
private fun RegionTag(
    region: Region,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFECFDF5),
        border = BorderStroke(1.dp, Color(0xFF10B981))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val displayText = if (region.sggName.isNotBlank() &&
                !region.sdName.contains("특별시") &&
                !region.sdName.contains("광역시") &&
                !region.sdName.contains("특별자치시") &&
                !region.sdName.contains("특별자치도")) {
                region.sggName
            } else {
                region.sdName
            }

            Text(
                text = displayText,
                color = Color(0xFF065F46),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "제거",
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onRemove() },
                tint = Color(0xFF10B981)
            )
        }
    }
}

@Composable
private fun SelectableRegionCard(
    region: Region,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onToggle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                Color(0xFFFEF3C7)
            } else {
                Color.White
            }
        ),
        border = BorderStroke(
            2.dp,
            if (isSelected) Color(0xFFF59E0B) else Color(0xFFE5E7EB)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🏞️",
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = region.sdName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color(0xFF92400E) else Color(0xFF374151)
            )

            if (region.sggName.isNotBlank()) {
                Text(
                    text = region.sggName,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (isSelected) {
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ThemesStepContent(
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TravelTheme.values().toList().chunked(2).forEach { themePair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                themePair.forEach { theme ->
                    ThemeCard(
                        theme = theme,
                        isSelected = uiState.selectedThemes.contains(theme),
                        onToggle = { viewModel.toggleThemeSelection(theme) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (themePair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemeCard(
    theme: TravelTheme,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = when (theme) {
        TravelTheme.CULTURE_HISTORY -> Pair(Color(0xFFFEE2E2), Color(0xFFDC2626))
        TravelTheme.NATURE_HEALING -> Pair(Color(0xFFECFDF5), Color(0xFF10B981))
        TravelTheme.FOOD -> Pair(Color(0xFFFEF3C7), Color(0xFFF59E0B))
        TravelTheme.PHOTO_SPOT -> Pair(Color(0xFFFED7AA), Color(0xFFEA580C))
        TravelTheme.FESTIVAL_ACTIVITY -> Pair(Color(0xFFDDD6FE), Color(0xFF7C3AED))
    }

    Card(
        modifier = modifier.clickable { onToggle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) colors.first else Color.White
        ),
        border = BorderStroke(
            2.dp,
            if (isSelected) colors.second else Color(0xFFE5E7EB)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = theme.icon,
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = theme.displayName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) colors.second else Color(0xFF374151),
                textAlign = TextAlign.Center
            )

            if (isSelected) {
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.second,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CompanionStepContent(
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CompanionType.values().toList().chunked(2).forEach { companionPair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                companionPair.forEach { companion ->
                    CompanionCard(
                        companionType = companion,
                        isSelected = uiState.selectedCompanionType == companion,
                        onSelect = { viewModel.updateCompanionType(companion) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (companionPair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CompanionCard(
    companionType: CompanionType,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emoji = when (companionType) {
        CompanionType.ALONE -> "🧘‍♀️"
        CompanionType.FRIEND -> "👫"
        CompanionType.FAMILY -> "👨‍👩‍👧‍👦"
        CompanionType.COUPLE -> "💑"
        CompanionType.CHILDREN -> "👶"
    }

    Card(
        modifier = modifier.clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                Color(0xFFECFDF5)
            } else {
                Color.White
            }
        ),
        border = BorderStroke(
            2.dp,
            if (isSelected) Color(0xFF10B981) else Color(0xFFE5E7EB)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                fontSize = 40.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = companionType.displayName,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) Color(0xFF065F46) else Color(0xFF374151)
            )

            if (isSelected) {
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun StyleStepContent(
    uiState: ScheduleCreateUiState,
    viewModel: ScheduleCreateViewModel
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TravelStyle.values().forEach { style ->
            TravelStyleCard(
                style = style,
                isSelected = uiState.selectedTravelStyle == style,
                onSelect = { viewModel.updateTravelStyle(style) }
            )
        }
    }
}

@Composable
private fun TravelStyleCard(
    style: TravelStyle,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val colors = when (style) {
        TravelStyle.FAST -> Pair(Color(0xFFFEF3C7), Color(0xFFF59E0B))
        TravelStyle.SLOW -> Pair(Color(0xFFFCE7F3), Color(0xFFEC4899))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) colors.first else Color.White
        ),
        border = BorderStroke(
            2.dp,
            if (isSelected) colors.second else Color(0xFFE5E7EB)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = style.icon,
                fontSize = 48.sp,
                modifier = Modifier.padding(end = 20.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = style.displayName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) colors.second else Color(0xFF1F2937)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = style.description,
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280),
                    lineHeight = 20.sp
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.second,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}