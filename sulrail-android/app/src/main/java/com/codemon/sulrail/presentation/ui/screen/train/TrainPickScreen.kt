package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.train.TrainSchedule
import com.codemon.sulrail.presentation.theme.secondaryLight
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.NormalModal
import com.codemon.sulrail.presentation.util.DateTimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainPickScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToScheduleDetail: (Long) -> Unit = {},
    viewModel: TrainPickViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    
    LaunchedEffect(listState) {
        snapshotFlow { 
            val layoutInfo = listState.layoutInfo
            val totalItemsCount = layoutInfo.totalItemsCount
            val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisibleItemIndex to totalItemsCount
        }.collect { (lastVisibleItemIndex, totalItemsCount) ->
            val currentState = viewModel.uiState.value
            
            val shouldLoadMore = currentState.trainSchedules.isNotEmpty() &&
                currentState.hasMorePages &&
                !currentState.isLoading &&
                !currentState.isLoadingMore &&
                lastVisibleItemIndex >= totalItemsCount - 3 &&
                totalItemsCount > 0
            
            if (shouldLoadMore) {
                viewModel.loadNextPage()
            }
        }
    }

    LaunchedEffect(uiState.planCreationSuccess) {
        if (uiState.planCreationSuccess) {
            viewModel.clearPlanCreationState()
            onNavigateToScheduleDetail(uiState.scheduleId)
        }
    }

    LaunchedEffect(uiState.planCreationError) {
        uiState.planCreationError?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearPlanCreationState()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                            state = listState,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            items(
                                count = uiState.trainSchedules.size,
                                key = { index -> uiState.trainSchedules[index].hashCode() }
                            ) { index ->
                                val trainSchedule = uiState.trainSchedules[index]
                                
                                TrainScheduleItem(
                                    trainSchedule = trainSchedule,
                                    onSelectTrain = { viewModel.showTrainConfirmModal(trainSchedule) },
                                    isLoading = uiState.isCreatingPlan
                                )
                                
                                // 마지막 아이템이 아닌 경우 구분선 추가
                                if (index < uiState.trainSchedules.size - 1) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = Color(0xFFE0E0E0)
                                    )
                                }
                            }
                            
                            // 더 많은 페이지가 있고 로딩 중일 때 로딩 인디케이터 표시
                            if (uiState.isLoadingMore) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.dp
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
    
    if (uiState.showConfirmModal && uiState.selectedTrain != null) {
        NormalModal(
            title = "기차 계획 추가",
            message = "${uiState.selectedTrain!!.trainGradeName}을(를) 일정에 추가하시겠습니까?",
            confirmText = "추가",
            cancelText = "취소",
            onConfirm = {
                viewModel.confirmTrainSelection()
            },
            onDismiss = {
                viewModel.hideConfirmModal()
            }
        )
    }
}


@Composable
fun TrainScheduleItem(
    trainSchedule: TrainSchedule,
    onSelectTrain: () -> Unit,
    isLoading: Boolean = false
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 출발 시각
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "출발",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateTimeUtils.formatTrainTime(trainSchedule.depPlanTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // 화살표
                Text(
                    text = "→",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 12.dp)
                )
                
                // 도착 시각
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "도착",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateTimeUtils.formatTrainTime(trainSchedule.arrPlanTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        TextButton(
            onClick = onSelectTrain,
            enabled = !isLoading,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "선택",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}