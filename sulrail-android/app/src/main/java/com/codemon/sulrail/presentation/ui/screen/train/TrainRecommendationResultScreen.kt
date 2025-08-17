package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.train.TrainRecommendation
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.TrainLoading
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private fun formatTimeToHHmm(timeString: String): String {
    return try {
        val dateTime = LocalDateTime.parse(timeString)
        dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        timeString
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainRecommendationResultScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToScheduleDetail: () -> Unit = {},
    viewModel: TrainRecommendationResultViewModel? = null
) {
    val actualViewModel = viewModel ?: hiltViewModel<TrainRecommendationResultViewModel>()
    val uiState by actualViewModel.uiState.collectAsState()

    var minimumLoadingTime by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000) // 2초 delay
        minimumLoadingTime = false
    }

    when {
        uiState.isLoading || minimumLoadingTime -> {
            TrainLoading()
        }

        uiState.errorMessage != null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                ErrorMessage(
                    errorMessage = uiState.errorMessage,
                    onErrorCleared = { actualViewModel.clearError() }
                )
            }
        }

        else -> {
            Scaffold(
                topBar = {
                    CenterAlignedAppBar(
                        title = "설레일 기차 추천",
                        onNavigationClick = onNavigateBack
                    )
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { paddingValues ->
                TrainRecommendationResultContent(
                    modifier = Modifier.padding(top = paddingValues.calculateTopPadding()),
                    uiState = uiState,
                    onTrainSelect = { recommendation ->
                        actualViewModel.selectTrainRecommendation(recommendation)
                    },
                    onAddToSchedule = {
                        actualViewModel.addTrainToSchedule(onNavigateToScheduleDetail)
                    }
                )
            }
        }
    }
}

@Composable
private fun TrainRecommendationResultContent(
    modifier: Modifier = Modifier,
    uiState: TrainRecommendationResultUiState,
    onTrainSelect: (TrainRecommendation) -> Unit,
    onAddToSchedule: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 애니메이션 상태
        val infiniteTransition = rememberInfiniteTransition(label = "info_animation")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.02f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale_animation"
        )
        
        val iconRotation by infiniteTransition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = EaseInOutSine),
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
                        text = when {
                            uiState.trainRecommendations.isEmpty() -> "추천 가능한 기차가 없습니다."
                            else -> "설레일이 추천하는 기차 목록입니다."
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            uiState.trainRecommendations.isEmpty() -> "다른 시간대나 플랜을 선택해보세요."
                            else -> "원하는 기차를 선택하여 일정에 추가하세요."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (uiState.trainRecommendations.isEmpty()) {
            // 빈 상태 처리
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Train,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    )
                    Text(
                        text = "추천 가능한 기차가 없습니다",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "다른 시간대의 플랜을 선택하거나\n나중에 다시 시도해보세요",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // 기차 추천 리스트
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(
                    items = uiState.trainRecommendations,
                    key = { index, _ -> "train_recommendation_$index" }
                ) { index, recommendation ->
                    TrainRecommendationCard(
                        recommendation = recommendation,
                        isSelected = uiState.selectedTrainRecommendation == recommendation,
                        onClick = { onTrainSelect(recommendation) }
                    )
                }
                
                // 하단 여백
                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }

    // 선택된 기차가 있을 때 일정에 추가 버튼 표시
    if (uiState.selectedTrainRecommendation != null) {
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
                    onClick = onAddToSchedule,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    enabled = !uiState.isCreatingPlan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryLight
                    )
                ) {
                    if (uiState.isCreatingPlan) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (uiState.isCreatingPlan) "추가 중..." else "내 일정에 추가",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainRecommendationCard(
    recommendation: TrainRecommendation,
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
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    modifier
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // 기차 정보 헤더
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 기차 종류
                Surface(
                    color = primaryLight.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = recommendation.trainGradeName,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryLight
                    )
                }
                
                // 기차 번호
                Text(
                    text = "No. ${recommendation.trainNo}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 출발-도착 정보
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = recommendation.depPlaceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatTimeToHHmm(recommendation.depPlanTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.Train,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .size(24.dp),
                    tint = primaryLight
                )
                
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = recommendation.arrPlaceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = formatTimeToHHmm(recommendation.arrPlanTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End
                    )
                }
            }
            
            // 추천 이유
            if (recommendation.recommendationReason.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = primaryLight
                    )
                    Text(
                        text = recommendation.recommendationReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun TrainRecommendationResultScreenPreview(
    uiState: TrainRecommendationResultUiState,
    onNavigateBack: () -> Unit = {},
    onNavigateToScheduleDetail: () -> Unit = {},
    onTrainSelect: (TrainRecommendation) -> Unit = {},
    onAddToSchedule: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "기차 추천 결과",
                onNavigationClick = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        TrainRecommendationResultContent(
            modifier = Modifier.padding(paddingValues),
            uiState = uiState,
            onTrainSelect = onTrainSelect,
            onAddToSchedule = onAddToSchedule
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrainRecommendationResultScreenWithDataPreview() {
    val sampleRecommendations = listOf(
        TrainRecommendation(
            trainNo = 101,
            depStationId = 0L,
            arrStationId = 0L,
            depPlaceName = "서울",
            arrPlaceName = "부산",
            depPlanTime = "08:30",
            arrPlanTime = "11:00",
            trainGradeName = "KTX",
            recommendationReason = "가장 빠른 시간에 도착할 수 있습니다"
        ),
        TrainRecommendation(
            trainNo = 205,
            depStationId = 0L,
            arrStationId = 0L,
            depPlaceName = "서울",
            arrPlaceName = "부산",
            depPlanTime = "09:15",
            arrPlanTime = "12:30",
            trainGradeName = "ITX-새마을",
            recommendationReason = "경제적인 가격으로 편리하게 이용 가능합니다"
        ),
        TrainRecommendation(
            trainNo = 1234,
            depStationId = 0L,
            arrStationId = 0L,
            depPlaceName = "서울",
            arrPlaceName = "부산",
            depPlanTime = "10:00",
            arrPlanTime = "15:45",
            trainGradeName = "무궁화호",
            recommendationReason = "저렴한 요금으로 여행을 즐길 수 있습니다"
        )
    )

    val sampleUiState = TrainRecommendationResultUiState(
        scheduleId = 1L,
        planId = 1L,
        trainRecommendations = sampleRecommendations,
        selectedTrainRecommendation = sampleRecommendations[1]
    )

    SulrailTheme {
        TrainRecommendationResultScreenPreview(
            uiState = sampleUiState
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrainRecommendationResultLoadingPreview() {
    val loadingUiState = TrainRecommendationResultUiState(
        scheduleId = 1L,
        planId = 1L,
        isLoading = true
    )

    SulrailTheme {
        TrainRecommendationResultScreenPreview(
            uiState = loadingUiState
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrainRecommendationResultEmptyPreview() {
    val emptyUiState = TrainRecommendationResultUiState(
        scheduleId = 1L,
        planId = 1L,
        trainRecommendations = emptyList()
    )

    SulrailTheme {
        TrainRecommendationResultScreenPreview(
            uiState = emptyUiState
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrainRecommendationCardPreview() {
    val sampleRecommendation = TrainRecommendation(
        trainNo = 101,
        depStationId = 0L,
        arrStationId = 0L,
        depPlaceName = "서울",
        arrPlaceName = "부산",
        depPlanTime = "08:30",
        arrPlanTime = "11:00",
        trainGradeName = "KTX",
        recommendationReason = "가장 빠른 시간에 도착할 수 있어 일정에 여유가 생깁니다"
    )

    SulrailTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrainRecommendationCard(
                recommendation = sampleRecommendation,
                isSelected = false,
                onClick = {}
            )
            
            TrainRecommendationCard(
                recommendation = sampleRecommendation,
                isSelected = true,
                onClick = {}
            )
        }
    }
}