package com.codemon.sulrail.presentation.ui.component.travel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.Gender
import com.codemon.sulrail.domain.entity.MBTI
import com.codemon.sulrail.domain.entity.Member
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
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
    
    Box(modifier = modifier) {
        Card(
            modifier = Modifier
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
                        .height(160.dp)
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                }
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
                regionNames = emptyList(),
                plans = emptyList()
            ),
            owner = Member(
                memberId = 1L,
                username = "sampleuser",
                password = "password123",
                googleEmail = "sample@gmail.com",
                kakaoEmail = null,
                sulrailSpeed = 160,
                name = "홍길동",
                phone = "010-1234-5678",
                birthDate = "1990-01-01",
                gender = Gender.MALE,
                nickname = "길동이",
                profile = "https://example.com/profile.jpg",
                introduction = "안녕하세요! 여행을 사랑하는 길동입니다.",
                mbti = MBTI.INFP,
                createdAt = "2024-08-15",
                updatedAt = "2024-08-17",
                isDeleted = false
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
                regionNames = emptyList(),
                plans = emptyList()
            ),
            owner = Member(
                memberId = 1L,
                username = "sampleuser",
                password = "password123",
                googleEmail = "sample@gmail.com",
                kakaoEmail = null,
                sulrailSpeed = 160,
                name = "홍길동",
                phone = "010-1234-5678",
                birthDate = "1990-01-01",
                gender = Gender.MALE,
                nickname = "길동이",
                profile = "https://example.com/profile.jpg",
                introduction = "안녕하세요! 여행을 사랑하는 길동입니다.",
                mbti = MBTI.INFP,
                createdAt = "2024-08-15",
                updatedAt = "2024-08-17",
                isDeleted = false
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