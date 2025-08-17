package com.codemon.sulrail.presentation.ui.screen.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.schedule.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.schedule.ClosestSchedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.schedule.checklist.TravelChecklist
import com.codemon.sulrail.presentation.ui.component.LoadingIndicator
import com.codemon.sulrail.presentation.ui.component.ToastMessage
import com.codemon.sulrail.presentation.ui.component.schedule.ScheduleCard
import com.codemon.sulrail.presentation.ui.component.schedule.AiCourseCard
import com.codemon.sulrail.presentation.ui.component.schedule.EmptyScheduleCard
import com.codemon.sulrail.presentation.ui.component.schedule.ChecklistCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMainScreen(
    viewModel: ScheduleMainViewModel = hiltViewModel(),
    onNavigateToCreateSchedule: () -> Unit = {},
    onNavigateToAiRecommendation: () -> Unit = {},
    onNavigateToScheduleDetail: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // 화면이 다시 보여질 때마다 스케줄 목록 새로고침
    LaunchedEffect(Unit) {
        viewModel.refreshSchedules()
    }

    // Toast 메시지 처리
    ToastMessage(
        message = uiState.toastMessage,
        onMessageCleared = { viewModel.clearToastMessage() }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        if (uiState.isLoading) {
            LoadingIndicator()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Hero Section - 그라디언트 인사말 섹션
                item {
                    HeroSection(
                        onCreateScheduleClick = {
                            viewModel.onCreateScheduleClick()
                            onNavigateToCreateSchedule()
                        },
                        onAiRecommendationClick = {
                            viewModel.onAiCourseRecommendationClick()
                            onNavigateToAiRecommendation()
                        }
                    )
                }

                // 가장 가까운 일정 섹션
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ClosestScheduleSection(
                            closestSchedule = uiState.closestSchedule
                        )
                    }
                }

                // 현재 내 일정 섹션
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        CurrentScheduleSection(
                            schedules = uiState.currentSchedules,
                            viewModel = viewModel,
                            onCreateScheduleClick = {
                                viewModel.onCreateScheduleClick()
                                onNavigateToCreateSchedule()
                            },
                            onAiRecommendationClick = {
                                viewModel.onAiCourseRecommendationClick()
                                onNavigateToAiRecommendation()
                            },
                            onNavigateToScheduleDetail = onNavigateToScheduleDetail
                        )
                    }
                }

                // 여행 준비 체크리스트 섹션
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        TravelChecklistSection(
                            checklist = uiState.travelChecklist,
                            onChecklistItemToggle = viewModel::onChecklistItemToggle
                        )
                    }
                }

                // About 내일로 패스권 섹션
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        AboutNailroPassSection()
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSection(
    onCreateScheduleClick: () -> Unit,
    onAiRecommendationClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        Color(0xFFB2CCFF)
                    )
                ),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Column (
            modifier = Modifier.fillMaxWidth()
        ){
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(
                        id = R.drawable.ic_place_3d
                    ),
                    contentDescription = "아이콘",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(75.dp)
                )
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "설레일과 함께 여행 계획하기!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "최적의 여행 계획을 세워보세요",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
//                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

    }
}

@Composable
private fun AboutNailroPassSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5)),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // 헤더
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_info_3d),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(end = 6.dp)
                    )
                    Text(
                        text = "About 내일로 패스권",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF6A1B9A),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 혜택 리스트
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PassBenefitItem(
                        iconRes = R.drawable.ic_rocket_3d,
                        title = "전국 어디든 자유로운 무제한 여행",
                        description = "KTX 포함, 지정된 기차 노선 무제한 탑승 가능"
                    )

                    PassBenefitItem(
                        iconRes = R.drawable.ic_coin_3d,
                        title = "파격적인 요금 할인",
                        description = "서울-부산 왕복도 절반 가격, 만29세 이하 추가 할인"
                    )

                    PassBenefitItem(
                        iconRes = R.drawable.ic_lightning_3d,
                        title = "좌석 지정과 편리함",
                        description = "KTX 1일 1회, 일반열차 1일 2회 좌석 무료 지정 가능"
                    )

                    PassBenefitItem(
                        iconRes = R.drawable.ic_card_3d,
                        title = "다양한 제휴 혜택과 쿠폰",
                        description = "혜택 역 지정 시 여행지 기념품, 할인쿠폰 등 제공"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ADULT 요금제
            Text(
                text = "ADULT (연령제한 없음)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 선택 3일권
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "선택 3일권",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "100,000원",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6A1B9A),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // 연속 7일권 (인기)
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF6A1B9A)),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "연속 7일권",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "인기",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier
                                    .background(
                                        Color.White.copy(alpha = 0.3f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "110,000원",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // YOUTH 요금제
            Text(
                text = "YOUTH (29세 이하)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 선택 3일권
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "선택 3일권",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "70,000원",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6A1B9A),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // 연속 7일권
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "연속 7일권",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "80,000원",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6A1B9A),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassBenefitItem(
    iconRes: Int,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier
                .size(36.dp)
                .padding(end = 12.dp)
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun CurrentScheduleSection(
    schedules: List<ScheduleWithDetails>,
    viewModel: ScheduleMainViewModel,
    onCreateScheduleClick: () -> Unit,
    onAiRecommendationClick: () -> Unit,
    onNavigateToScheduleDetail: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF)),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calender_3d),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(end = 6.dp)
                    )
                    Text(
                        text = "내 여행 계획",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1565C0),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (schedules.isEmpty()) "첫 번째 여행을 계획해보세요!" else "진행 중인 여행들을 확인해보세요",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0)
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (schedules.isEmpty()) {
                // 빈 상태
                EmptyScheduleCard(
                    onCreateScheduleClick = onCreateScheduleClick,
                    onAiRecommendationClick = onAiRecommendationClick
                )
            } else {
                // 일정 목록이 있는 경우 - 세로 스크롤로 최대 2개까지 보이도록
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp) // 2개 카드 + 간격을 고려한 높이 (120 * 2 + 12 + 8)
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(schedules) { scheduleWithDetails ->
                            ScheduleCard(
                                scheduleWithDetails = scheduleWithDetails,
                                onClick = { onNavigateToScheduleDetail(scheduleWithDetails.schedule.scheduleId) },
                                onDeleteClick = { viewModel.deleteSchedule(scheduleWithDetails.schedule.scheduleId) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}


@Composable
private fun TravelChecklistSection(
    checklist: List<TravelChecklist>,
    onChecklistItemToggle: (String, Boolean) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check_3d),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(end = 6.dp)
                    )
                    Text(
                        text = "여행 준비 체크리스트",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    painter = painterResource(
                        id = if (isExpanded) R.drawable.ic_arrow_up_fill else R.drawable.ic_arrow_down_fill
                    ),
                    contentDescription = if (isExpanded) "접기" else "펼치기",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "여행 전 필요한 준비물들을 체크해보세요",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF2E7D32)
            )

            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))

                // 카테고리별로 그룹화
                val groupedChecklist = checklist.groupBy { it.category }

                groupedChecklist.forEach { (category, items) ->
                    ChecklistCard(
                        category = category,
                        items = items,
                        onChecklistItemToggle = onChecklistItemToggle
                    )
                }
            }
        }
    }
}

@Composable
private fun ClosestScheduleSection(
    closestSchedule: ClosestSchedule?
) {
    if (closestSchedule == null) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_fire_3d),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(end = 6.dp)
                    )
                    Text(
                        text = "다가오는 일정",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "가장 가까운 일정을 확인해보세요!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE65100)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 일정 정보 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    when (val plan = closestSchedule.plan) {
                        is com.codemon.sulrail.domain.entity.schedule.plan.Plan.PlacePlan -> {
                            Text(
                                text = "📍 ${plan.place.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.calendar),
                                    contentDescription = "날짜",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${plan.date}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            plan.startTime?.let { time ->
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "⏰ 시작 시간: $time",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        is com.codemon.sulrail.domain.entity.schedule.plan.Plan.TrainPlan -> {
                            Text(
                                text = "🚄 ${plan.departureStation.name} → ${plan.arrivalStation.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "열차: ${plan.trainType}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF1976D2),
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "출발: ${plan.departureTime}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = "도착: ${plan.arrivalTime}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        is com.codemon.sulrail.domain.entity.schedule.plan.Plan.CustomPlan -> {
                            Text(
                                text = "📝 ${plan.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.calendar),
                                    contentDescription = "날짜",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${plan.date}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            plan.startTime?.let { time ->
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "⏰ 시작 시간: $time",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (plan.content.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = plan.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}