package com.codemon.sulrail.presentation.ui.screen.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.schedule.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.schedule.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.schedule.checklist.TravelChecklist
import com.codemon.sulrail.presentation.ui.component.SectionTitle
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarNoButtons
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
        // Top App Bar
        CenterAlignedAppBarNoButtons(
            title = "일정"
        )

        if (uiState.isLoading) {
            LoadingIndicator()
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
    viewModel: ScheduleMainViewModel,
    onCreateScheduleClick: () -> Unit,
    onAiRecommendationClick: () -> Unit,
    onNavigateToScheduleDetail: (Long) -> Unit
) {
    Column {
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
                        onClick = { onNavigateToScheduleDetail(scheduleWithDetails.schedule.scheduleId) },
                        onDeleteClick = { viewModel.deleteSchedule(scheduleWithDetails.schedule.scheduleId) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 일정이 있어도 새로운 일정 생성 버튼들 표시
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCreateScheduleClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "직접 일정 생성하기",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Button(
                    onClick = onAiRecommendationClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "AI 코스 추천 받기",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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