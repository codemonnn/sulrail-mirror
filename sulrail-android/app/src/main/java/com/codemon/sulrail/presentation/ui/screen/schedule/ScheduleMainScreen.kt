package com.codemon.sulrail.presentation.ui.screen.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.composite.ChecklistCategory
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.composite.TravelChecklist
import com.codemon.sulrail.presentation.ui.component.SectionTitle
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarNoButtons
import com.codemon.sulrail.presentation.ui.component.travel.ScheduleCard
import com.codemon.sulrail.presentation.ui.component.travel.AiCourseCard
import com.codemon.sulrail.presentation.ui.component.travel.EmptyScheduleCard
import com.codemon.sulrail.presentation.ui.component.travel.ChecklistCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMainScreen(
    viewModel: ScheduleMainViewModel = hiltViewModel(),
    onNavigateToCreateSchedule: () -> Unit = {},
    onNavigateToAiRecommendation: () -> Unit = {},
    onNavigateToScheduleDetail: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        CenterAlignedAppBarNoButtons(
            title = "일정"
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 현재 내 일정 섹션
                item {
                    CurrentScheduleSection(
                        schedules = uiState.currentSchedules,
                        onCreateScheduleClick = {
                            viewModel.onCreateScheduleClick()
                            onNavigateToCreateSchedule()
                        },
                        onAiRecommendationClick = {
                            viewModel.onAiCourseRecommendationClick()
                            onNavigateToAiRecommendation()
                        },
                        onScheduleClick = { scheduleId ->
                            viewModel.onScheduleClick(scheduleId)
                            onNavigateToScheduleDetail(scheduleId)
                        }
                    )
                }

                // AI 추천 코스 섹션
                item {
                    AiRecommendedCoursesSection(
                        courses = uiState.aiRecommendedCourses
                    )
                }

                // 여행 준비 체크리스트 섹션
                item {
                    TravelChecklistSection(
                        checklist = uiState.travelChecklist,
                        onChecklistItemToggle = viewModel::onChecklistItemToggle
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentScheduleSection(
    schedules: List<ScheduleWithDetails>,
    onCreateScheduleClick: () -> Unit,
    onAiRecommendationClick: () -> Unit,
    onScheduleClick: (Long) -> Unit
) {
    Column {
        // 기존 Text를 SectionTitle로 교체
        SectionTitle(
            title = "현재 내 일정"
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (schedules.isEmpty()) {
            // 빈 상태
            EmptyScheduleCard(
                onCreateScheduleClick = onCreateScheduleClick,
                onAiRecommendationClick = onAiRecommendationClick
            )
        } else {
            // 일정 목록이 있는 경우
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(schedules) { scheduleWithDetails ->
                    ScheduleCard(
                        scheduleWithDetails = scheduleWithDetails,
                        onClick = { onScheduleClick(scheduleWithDetails.schedule.scheduleId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiRecommendedCoursesSection(
    courses: List<AiRecommendedCourse>
) {
    Column {
        // 기존 Text를 SectionTitle로 교체
        SectionTitle(
            title = "AI 추천 코스"
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(courses) { course ->
                AiCourseCard(
                    course = course
                )
            }
        }
    }
}

@Composable
private fun TravelChecklistSection(
    checklist: List<TravelChecklist>,
    onChecklistItemToggle: (String, Boolean) -> Unit
) {
    Column {
        // 기존 Text를 SectionTitle로 교체
        SectionTitle(
            title = "여행 준비 체크리스트"
        )

        Spacer(modifier = Modifier.height(16.dp))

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

@Composable
private fun ScheduleCard(
    scheduleWithDetails: ScheduleWithDetails,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(280.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            // 이미지 또는 배경
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_train_fill),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = scheduleWithDetails.route ?: "설레일 여행",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = scheduleWithDetails.schedule.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${scheduleWithDetails.schedule.startDate} ~ ${scheduleWithDetails.schedule.endDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row {
                    if (scheduleWithDetails.trainCount > 0) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_train_fill),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = " ${scheduleWithDetails.trainCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Icon(
                        painter = painterResource(id = R.drawable.ic_place_fill),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = " ${scheduleWithDetails.planCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AiCourseCard(
    course: AiRecommendedCourse,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(280.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box {
            Column {
                // 배경 이미지 영역
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.secondary,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                ) {
                    // 산 실루엣 이미지 등 추가 가능
                }

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = course.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // HOT/NEW 라벨
            if (course.isHot || course.isNew) {
                Card(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    colors = CardDefaults.cardColors(
                        containerColor = if (course.isHot) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (course.isHot) "HOT" else "NEW",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (course.isHot) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistItem(
    item: TravelChecklist,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isCompleted,
            onCheckedChange = onToggle,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.outline
            )
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (item.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null
        )
    }
}

private fun getCategoryTitle(category: ChecklistCategory): String {
    return when (category) {
        ChecklistCategory.RESERVATION -> "예약 확인"
        ChecklistCategory.PREPARATION -> "준비물"
        ChecklistCategory.DOCUMENT -> "서류"
        ChecklistCategory.SAFETY -> "안전"
    }
}