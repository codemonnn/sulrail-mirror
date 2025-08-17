package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.schedule.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.presentation.theme.SulrailTheme
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 일정 카드 컴포넌트
 * 일정 목록에서 사용되는 카드 형태의 UI
 */
@Composable
fun ScheduleCard(
    scheduleWithDetails: ScheduleWithDetails,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable { onClick() },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 헤더 섹션
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = scheduleWithDetails.schedule.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = "${scheduleWithDetails.schedule.startDate} ~ ${scheduleWithDetails.schedule.endDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delete_fill),
                            contentDescription = "삭제",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // 경로 표시 섹션
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    TrainRouteDisplay(
                        destinations = scheduleWithDetails.route?.split(" → ") ?: listOf("설레일", "여행")
                    )
                }
            }
        }
    
    // 삭제 확인 다이얼로그
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "일정 삭제",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "해당 일정을 삭제하겠습니까?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("확인")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("취소")
                }
            }
        )
    }
}

@Composable
private fun TrainRouteDisplay(
    destinations: List<String>
) {
    if (destinations.size <= 1) return
    
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(destinations) { index, destination ->
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 지역 점
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // 지역명
                    Text(
                        text = destination,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // 마지막이 아니면 연결선 표시
                if (index < destinations.size - 1) {
                    Column {
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .width(100.dp)
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ScheduleCardPreview() {
    SulrailTheme {
        val sampleSchedule = ScheduleWithDetails(
            schedule = Schedule(
                scheduleId = 1L,
                owner = BasicMember(
                    id = 1L,
                    nickname = "길동이",
                    profile = "https://example.com/profile.jpg"
                ),
                title = "부산 여행",
                startDate = LocalDate.now(),
                endDate = LocalDate.now(),
                createdAt = LocalDateTime.now(),
                regions = emptyList(),
                plans = emptyList()
            ),
            owner = BasicMember(
                id = 1L,
                nickname = "길동이",
                profile = "https://example.com/profile.jpg",
            ),
            route = "서울 → 부산",
            trainCount = 2,
            planCount = 5
        )

        ScheduleCard(
            scheduleWithDetails = sampleSchedule,
            onClick = {},
            onDeleteClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ScheduleCardLongTitlePreview() {
    SulrailTheme {
        val sampleSchedule = ScheduleWithDetails(
            schedule = Schedule(
                scheduleId = 1L,
                owner = BasicMember(
                    id = 1L,
                    nickname = "길동이",
                    profile = "https://example.com/profile.jpg"
                ),
                title = "부산 여행",
                startDate = LocalDate.now(),
                endDate = LocalDate.now(),
                createdAt = LocalDateTime.now(),
                regions = emptyList(),
                plans = emptyList()
            ),
            owner = BasicMember(
                id = 1L,
                nickname = "길동이",
                profile = "https://example.com/profile.jpg",
            ),
            route = "서울 → 부산 → 경주 → 대구",
            trainCount = 0,
            planCount = 12
        )
        
        ScheduleCard(
            scheduleWithDetails = sampleSchedule,
            onClick = {},
            onDeleteClick = {}
        )
    }
}