package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.train.TrainSchedule
import com.codemon.sulrail.presentation.theme.secondaryLight
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainPickScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: TrainPickViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "기차 시간표 조회",
                onNavigationClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .padding(12.dp)
        ) {
            // 기차 정보 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 출발역 -> 도착역
                    Text(
                        text = "${uiState.depPlaceName} → ${uiState.arrPlaceName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 날짜 + 새로고침
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.formattedDateTime,
                            style = MaterialTheme.typography.bodyMedium,
                            color = secondaryLight
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { viewModel.refreshTrainList() },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "새로고침",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.errorMessage ?: "알 수 없는 오류가 발생했습니다.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                // 열차 목록 카드
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        // 열차 목록 헤더
                        Text(
                            text = "기차 목록",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                        
                        // 열차 리스트 - LazyColumn으로 스크롤 가능
                        LazyColumn(
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            items(uiState.trainSchedules) { trainSchedule ->
                                TrainScheduleItem(
                                    trainSchedule = trainSchedule
                                )
                                
                                // 마지막 아이템이 아닌 경우 구분선 추가
                                if (uiState.trainSchedules.indexOf(trainSchedule) < uiState.trainSchedules.size - 1) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = Color(0xFFE0E0E0)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


fun formatTrainTime(time: String): String {
    return try {
        // LocalDateTime 형식인 경우 (ex: "2024-01-25T14:30:00")
        if (time.contains("T")) {
            val dateTime = java.time.LocalDateTime.parse(time)
            String.format("%02d-%02d %02d:%02d", 
                dateTime.monthValue, 
                dateTime.dayOfMonth,
                dateTime.hour, 
                dateTime.minute)
        }
        // "HHmm" 형식인 경우
        else if (time.length == 4 && time.all { it.isDigit() }) {
            val hour = time.substring(0, 2).toInt()
            val minute = time.substring(2, 4).toInt()
            String.format("%02d:%02d", hour, minute)
        }
        // "HH:mm" 형식인 경우
        else if (time.contains(":") && time.length <= 5) {
            time
        }
        else {
            // 다른 형식인 경우 그대로 반환
            time
        }
    } catch (e: Exception) {
        time // 파싱 실패 시 원본 반환
    }
}

@Composable
fun TrainScheduleItem(
    trainSchedule: TrainSchedule
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // 기차 등급
            Text(
                text = trainSchedule.trainGradeName,
                style = MaterialTheme.typography.titleMedium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 출발/도착 시간 정보
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 출발 시각
                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "출발",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatTrainTime(trainSchedule.depPlanTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // 화살표
                Text(
                    text = "→",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                )
                
                // 도착 시각
                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "도착",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatTrainTime(trainSchedule.arrPlanTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(50.dp))

        TextButton(
            onClick = { /* 선택 처리 */ },
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(
                text = "선택",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}