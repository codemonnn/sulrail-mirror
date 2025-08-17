package com.codemon.sulrail.presentation.ui.screen.chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.BasicRegion
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.AlertModal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ChatScheduleSelectScreen(
    onBackClick: () -> Unit = {},
    onComplete: (Long) -> Unit = {},
    viewModel: ChatScheduleSelectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedSchedule by remember { mutableStateOf<Schedule?>(null) }
    var showConfirmModal by remember { mutableStateOf(false) }
    
    ChatScheduleSelectScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onScheduleSelected = { schedule ->
            selectedSchedule = schedule
            showConfirmModal = true
        }
    )
    
    if (showConfirmModal && selectedSchedule != null) {
        AlertModal(
            title = "동행 스케줄 추가",
            message = "'${selectedSchedule!!.title}' 계획에 동행 스케줄을 추가하시겠습니까?",
            confirmText = "확인",
            cancelText = "취소",
            onDismiss = {
                showConfirmModal = false
                selectedSchedule = null
            },
            onConfirm = {
                selectedSchedule?.let { schedule ->
                    showConfirmModal = false
                    viewModel.createMateSchedule(
                        scheduleId = schedule.scheduleId,
                        onComplete = { onComplete(schedule.scheduleId) }
                    )
                    selectedSchedule = null
                }
            }
        )
    }
}

@Composable
private fun ChatScheduleSelectScreenContent(
    uiState: ChatScheduleSelectUiState,
    onBackClick: () -> Unit,
    onScheduleSelected: (Schedule) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ChatScheduleSelectHeader(onBackClick = onBackClick)
        
        ChatScheduleSelectContentArea(
            uiState = uiState,
            onScheduleSelected = onScheduleSelected
        )
    }
}

@Composable
private fun ChatScheduleSelectHeader(
    onBackClick: () -> Unit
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
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_left_fill),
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
                    text = "동행을 어떤 계획에 추가할까요?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "추가할 여행 계획을 선택해 주세요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun ChatScheduleSelectContentArea(
    uiState: ChatScheduleSelectUiState,
    onScheduleSelected: (Schedule) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.error ?: "알 수 없는 오류가 발생했습니다",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            uiState.schedules.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "생성된 여행 계획이 없습니다",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.schedules) { schedule ->
                        SchedulePlanCard(
                            schedule = schedule,
                            onClick = { onScheduleSelected(schedule) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SchedulePlanCard(
    schedule: Schedule,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = schedule.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.calendar),
                    contentDescription = "날짜",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${schedule.startDate.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))} ~ ${schedule.endDate.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            TrainRouteDisplay(destinations = schedule.regions.map { it.regionName })
        }
    }
}

@Composable
private fun TrainRouteDisplay(
    destinations: List<String>
) {
    val screenWidth = 320.dp
    val connectionLineWidth = (screenWidth - 36.dp) / 2
    
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        itemsIndexed(destinations) { index, destination ->
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = destination,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                if (index < destinations.size - 1) {
                    Column {
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .width(connectionLineWidth)
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatScheduleSelectScreenPreview() {
    SulrailTheme {
        ChatScheduleSelectScreenContent(
            uiState = ChatScheduleSelectUiState(
                schedules = listOf(
                    Schedule(
                        scheduleId = 1L,
                        title = "제주도 2박 3일 여행",
                        startDate = LocalDate.now(),
                        endDate = LocalDate.now().plusDays(2),
                        regions = listOf(
                            BasicRegion(regionCode = "", regionName = "제주시"),
                            BasicRegion(regionCode = "", regionName = "서귀포시")
                        ),
                        owner = BasicMember(
                            id = 1L,
                            nickname = "",
                            profile =  ""
                        ),
                        aiCreated = false,
                        createdAt = LocalDateTime.now(),
                        plans = emptyList()
                    ),
                    Schedule(
                        scheduleId = 2L,
                        title = "부산 경주 3박 4일 여행",
                        startDate = LocalDate.now().plusDays(7),
                        endDate = LocalDate.now().plusDays(10),
                        regions = listOf(
                            BasicRegion(regionCode = "", regionName = "부산"),
                            BasicRegion(regionCode = "", regionName = "경주"),
                            BasicRegion(regionCode = "", regionName = "울산")
                        ),
                        owner = BasicMember(
                            id = 1L,
                            nickname = "",
                            profile =  ""
                        ),
                        aiCreated = false,
                        createdAt = LocalDateTime.now(),
                        plans = emptyList()
                    ),
                    Schedule(
                        scheduleId = 3L,
                        title = "강릉 속초 당일치기",
                        startDate = LocalDate.now().plusDays(14),
                        endDate = LocalDate.now().plusDays(14),
                        regions = listOf(
                            BasicRegion(regionCode = "", regionName = "강릉"),
                            BasicRegion(regionCode = "", regionName = "속초")
                        ),
                        owner = BasicMember(
                            id = 1L,
                            nickname = "",
                            profile =  ""
                        ),
                        aiCreated = false,
                        createdAt = LocalDateTime.now(),
                        plans = emptyList()
                    )
                ),
                isLoading = false,
                error = null,
                mateRecruitmentId = 0L
            ),
            onBackClick = {},
            onScheduleSelected = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatScheduleSelectScreenEmptyPreview() {
    SulrailTheme {
        ChatScheduleSelectScreenContent(
            uiState = ChatScheduleSelectUiState(
                schedules = emptyList(),
                isLoading = false,
                error = null,
                mateRecruitmentId = 0L
            ),
            onBackClick = {},
            onScheduleSelected = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatScheduleSelectScreenLoadingPreview() {
    SulrailTheme {
        ChatScheduleSelectScreenContent(
            uiState = ChatScheduleSelectUiState(
                schedules = emptyList(),
                isLoading = true,
                error = null,
                mateRecruitmentId = 0L
            ),
            onBackClick = {},
            onScheduleSelected = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatScheduleSelectScreenErrorPreview() {
    SulrailTheme {
        ChatScheduleSelectScreenContent(
            uiState = ChatScheduleSelectUiState(
                schedules = emptyList(),
                isLoading = false,
                error = "네트워크 연결을 확인해주세요",
                mateRecruitmentId = 0L
            ),
            onBackClick = {},
            onScheduleSelected = {}
        )
    }
}