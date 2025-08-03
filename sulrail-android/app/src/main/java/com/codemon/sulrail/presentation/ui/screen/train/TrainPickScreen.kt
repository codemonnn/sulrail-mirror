package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.presentation.theme.backgroundLight
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.theme.secondaryLight
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainPickScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: TrainPickViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val trainList by viewModel.trainList.collectAsState()
    val selectedFilter by viewModel.currentFilter.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "탑승 열차 변경",
                onNavigationClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // 여행 구간
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "여행 구간", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundLight)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "서울 → 부산",
                    color = secondaryLight,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 날짜 + 새로고침 아이콘
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2025년 7월 25일 (목) 오후 2시 이후",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(4.dp)) // 텍스트와 아이콘 사이 간격
                IconButton(
                    onClick = { viewModel.refreshTrainList() },
                    modifier = Modifier.size(20.dp) // 작게 조절
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "새로고침",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 필터 버튼
            Row {
                FilterChip(
                    text = "전체",
                    selected = selectedFilter == TrainFilter.ALL,
                    onClick = { viewModel.setFilter(TrainFilter.ALL) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    text = "직통",
                    selected = selectedFilter == TrainFilter.DIRECT,
                    onClick = { viewModel.setFilter(TrainFilter.DIRECT) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    text = "경유",
                    selected = selectedFilter == TrainFilter.TRANSFER,
                    onClick = { viewModel.setFilter(TrainFilter.TRANSFER) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 열차 리스트
            LazyColumn {
                items(trainList) { (type, time, duration) ->
                    TrainItem(
                        trainType = type,
                        time = time,
                        duration = duration
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) primaryLight else Color.White,
        border = BorderStroke(1.dp, primaryLight),
        modifier = Modifier
            .height(32.dp)
            .clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(text = text, style = MaterialTheme.typography.bodySmall)
        }
    }
}


@Composable
fun TrainItem(trainType: String, time: String, duration: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = trainType, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$time   $duration",
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryLight
                )
            }
            Button(
                onClick = { /* 선택 처리 */ },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryLight)
            ) {
                Text("선택")
            }
        }
    }
}

@Preview(showBackground = true, name = "Train Pick Preview")
@Composable
fun TrainPickScreenPreview() {
    MaterialTheme {
        TrainPickScreen()
    }
}
