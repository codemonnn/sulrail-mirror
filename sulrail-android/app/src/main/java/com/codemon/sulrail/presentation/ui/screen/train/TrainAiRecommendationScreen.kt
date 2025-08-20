package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.entity.schedule.place.Place
import com.codemon.sulrail.domain.entity.schedule.train.Station
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.LoadingIndicator
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainAiRecommendationScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToAiRecommendation: (Long, Long) -> Unit = { _, _ -> },
    viewModel: TrainAiRecommendationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "설레일 기차 추천",
                onNavigationClick = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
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
            
            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    ErrorMessage(
                        errorMessage = uiState.errorMessage,
                        onErrorCleared = { viewModel.clearError() }
                    )
                }
            }
            
            else -> {
                TrainAiRecommendationContent(
                    modifier = Modifier.padding(paddingValues),
                    uiState = uiState,
                    onPlanSelect = { planId -> viewModel.selectPlan(planId) },
                    onAiRecommendationClick = { 
                        uiState.selectedPlanId?.let { planId ->
                            onNavigateToAiRecommendation(uiState.scheduleId, planId)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TrainAiRecommendationContent(
    modifier: Modifier = Modifier,
    uiState: TrainAiRecommendationUiState,
    onPlanSelect: (Long) -> Unit,
    onAiRecommendationClick: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 애니메이션 상태
        val infiniteTransition = rememberInfiniteTransition(label = "info_animation")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.03f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale_animation"
        )
        
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.8f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha_animation"
        )
        
        val iconRotation by infiniteTransition.animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "icon_rotation"
        )

        // 안내 문구
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                },
            colors = CardDefaults.cardColors(
                containerColor = primaryLight.copy(alpha = 0.1f)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = primaryLight,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            rotationZ = iconRotation
                        }
                )
                
                Column {
                    Text(
                        text = "기차를 추천받을 일정을 선택해주세요.",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "선택한 일정 이후 시간대 기차가 추천됩니다.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 플랜 리스트
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 날짜별로 그룹화된 리스트 생성
            val groupedPlans = uiState.plans.groupBy { it.date }
            
            groupedPlans.forEach { (date, plansForDate) ->
                // 날짜 구분선
                item(key = "date_$date") {
                    DateDivider(date = date)
                }
                
                // 해당 날짜의 플랜들
                itemsIndexed(
                    items = plansForDate,
                    key = { _, plan -> "plan_${plan.id}" }
                ) { _, plan ->
                    PlanCard(
                        plan = plan,
                        isSelected = uiState.selectedPlanId == plan.id,
                        onClick = { onPlanSelect(plan.id) }
                    )
                }
            }
            
            // 하단 여백
            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    // AI 추천 받기 버튼 (플랜이 선택되었을 때만 표시)
    if (uiState.selectedPlanId != null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = onAiRecommendationClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryLight
                    )
                ) {
                    Text(
                        text = "선택",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun DateDivider(date: LocalDate) {
    val formatter = DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN)
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
        
        Text(
            text = date.format(formatter),
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    }
}

@Composable
private fun PlanCard(
    plan: Plan,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .let { modifier ->
                if (isSelected) {
                    modifier.border(
                        width = 2.dp,
                        color = primaryLight,
                        shape = RoundedCornerShape(12.dp)
                    )
                } else {
                    modifier
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 플랜 타입에 따른 아이콘
            PlanTypeIcon(plan = plan)
            
            // 플랜 정보
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = when (plan) {
                        is Plan.PlacePlan -> plan.place.name
                        is Plan.TrainPlan -> "${plan.departureStation.name} → ${plan.arrivalStation.name}"
                        is Plan.CustomPlan -> plan.title
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                when (plan) {
                    is Plan.PlacePlan -> {
                        val category = plan.place.firstCategory
                        if (category.isNotEmpty()) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val address = plan.place.streetAddress ?: plan.place.lotAddress
                        address?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                    is Plan.TrainPlan -> {
                        Text(
                            text = plan.trainType,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${plan.departureTime.format(DateTimeFormatter.ofPattern("HH:mm"))} ~ ${plan.arrivalTime.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                    is Plan.CustomPlan -> {
                        Text(
                            text = "나만의 장소",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (plan.address.isNotEmpty()) {
                            Text(
                                text = plan.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
                
                // 시간 정보
                plan.startTime?.let { time ->
                    Text(
                        text = time.format(DateTimeFormatter.ofPattern("HH:mm")),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanTypeIcon(
    plan: Plan
) {
    val (emoji, backgroundColor) = when (plan) {
        is Plan.PlacePlan -> {
            val category = plan.place.firstCategory
            when (category) {
                "음식점" -> "🍽️" to Color(0xFFFF6B6B)
                "가게", "시장" -> "🛍️" to Color(0xFF4ECDC4)
                "숙소" -> "🏨" to Color(0xFF9B59B6)
                "축제" -> "🎉" to Color(0xFFFFB74D)
                "명소" -> "📍" to primaryLight
                else -> "📍" to primaryLight
            }
        }
        is Plan.TrainPlan -> "🚄" to Color(0xFF4ECDC4)
        is Plan.CustomPlan -> "📝" to MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    }
    
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrainAiRecommendationScreenPreview() {
    val samplePlans = listOf(
        Plan.PlacePlan(
            id = 1L,
            date = LocalDate.now(),
            startTime = LocalTime.of(9, 0),
            distance = null,
            index = 0,
            place = Place(
                placeId = 1L,
                name = "경복궁",
                firstCategory = "명소",
                secondCategory = "역사유적지",
                streetAddress = "서울특별시 종로구 사직로 161",
                lotAddress = null,
                latitude = 37.5796,
                longitude = 126.9770
            )
        ),
        Plan.PlacePlan(
            id = 2L,
            date = LocalDate.now(),
            startTime = LocalTime.of(12, 0),
            distance = null,
            index = 0,
            place = Place(
                placeId = 2L,
                name = "토속촌",
                firstCategory = "음식점",
                secondCategory = "한식",
                streetAddress = "서울특별시 종로구 자하문로 5길 5",
                lotAddress = null,
                latitude = 37.5834,
                longitude = 126.9690
            )
        ),
        Plan.PlacePlan(
            id = 5L,
            date = LocalDate.now(),
            startTime = LocalTime.of(15, 0),
            distance = null,
            index = 0,
            place = Place(
                placeId = 5L,
                name = "동대문 디자인 플라자",
                firstCategory = "가게",
                secondCategory = "쇼핑몰",
                streetAddress = "서울특별시 중구 을지로 281",
                lotAddress = null,
                latitude = 37.5665,
                longitude = 127.0092
            )
        ),
        Plan.PlacePlan(
            id = 6L,
            date = LocalDate.now(),
            startTime = LocalTime.of(18, 0),
            distance = null,
            index = 0,
            place = Place(
                placeId = 6L,
                name = "롯데호텔 서울",
                firstCategory = "숙소",
                secondCategory = "호텔",
                streetAddress = "서울특별시 중구 을지로 30",
                lotAddress = null,
                latitude = 37.5651,
                longitude = 126.9895
            )
        ),
        Plan.TrainPlan(
            id = 3L,
            date = LocalDate.now().plusDays(1),
            startTime = LocalTime.of(8, 30),
            distance = null,
            index = 0,
            trainType = "KTX",
            departureStation = Station(1L, "서울", 37.5665, 126.9780),
            arrivalStation = Station(2L, "부산", 35.1796, 129.0756),
            departureTime = LocalDateTime.now().plusDays(1).withHour(8).withMinute(30),
            arrivalTime = LocalDateTime.now().plusDays(1).withHour(11).withMinute(0)
        ),
        Plan.CustomPlan(
            id = 4L,
            date = LocalDate.now().plusDays(1),
            startTime = LocalTime.of(14, 0),
            distance = null,
            index = 0,
            title = "해운대 해수욕장 산책",
            content = "나만의 장소",
            address = "부산광역시 해운대구 해운대해변로 264",
            latitude = 35.1587,
            longitude = 129.1603
        )
    )

    val sampleUiState = TrainAiRecommendationUiState(
        isLoading = false,
        errorMessage = null,
        scheduleId = 1L,
        plans = samplePlans,
        selectedPlanId = 2L
    )

    SulrailTheme {
        Scaffold(
            topBar = {
                CenterAlignedAppBar(
                    title = "기차 추천",
                    onNavigationClick = {}
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            TrainAiRecommendationContent(
                modifier = Modifier.padding(paddingValues),
                uiState = sampleUiState,
                onPlanSelect = {},
                onAiRecommendationClick = {}
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun TrainAiRecommendationScreenLoadingPreview() {
    val loadingUiState = TrainAiRecommendationUiState(
        isLoading = true,
        errorMessage = null,
        scheduleId = 1L,
        plans = emptyList(),
        selectedPlanId = null
    )

    SulrailTheme {
        Scaffold(
            topBar = {
                CenterAlignedAppBar(
                    title = "기차 추천",
                    onNavigationClick = {}
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(color = primaryLight)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlanCardPreview() {
    val samplePlan = Plan.PlacePlan(
        id = 1L,
        date = LocalDate.now(),
        startTime = LocalTime.of(9, 0),
        distance = null,
        index = 0,
        place = Place(
            placeId = 1L,
            name = "경복궁",
            firstCategory = "명소",
            secondCategory = "역사유적지",
            streetAddress = "서울특별시 종로구 사직로 161",
            lotAddress = null,
            latitude = 37.5796,
            longitude = 126.9770
        )
    )

    SulrailTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlanCard(
                plan = samplePlan,
                isSelected = false,
                onClick = {}
            )
            
            PlanCard(
                plan = samplePlan,
                isSelected = true,
                onClick = {}
            )
        }
    }
}

