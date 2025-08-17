@file:OptIn(ExperimentalMaterial3Api::class)

package com.codemon.sulrail.presentation.ui.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.codemon.sulrail.R
import kotlinx.coroutines.delay

data class LoadingStep(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val colorStart: Color,
    val colorEnd: Color
)

@Composable
fun LoadingAi(
    estimatedTimeSeconds: Int = 300, // 기본 5분(300초) 예상
    travelDays: Int = 1 // 여행 일수 (기본 1일)
) {
    val loadingSteps = listOf(
        LoadingStep(
            icon = Icons.Default.LocationOn,
            title = "여행지 분석",
            description = "선호하는 지역과 명소를 분석하고 있습니다",
            colorStart = Color(0xFF3B82F6),
            colorEnd = Color(0xFF06B6D4)
        ),
        LoadingStep(
            icon = Icons.Default.Schedule,
            title = "일정 최적화",
            description = "가장 효율적인 기차 시간표를 찾고 있습니다",
            colorStart = Color(0xFF8B5CF6),
            colorEnd = Color(0xFFEC4899)
        ),
        LoadingStep(
            icon = Icons.Default.Restaurant,
            title = "맛집 탐색",
            description = "현지 맛집과 카페 정보를 수집하고 있습니다",
            colorStart = Color(0xFFF97316),
            colorEnd = Color(0xFFEF4444)
        ),
        LoadingStep(
            icon = Icons.Default.CameraAlt,
            title = "포토스팟 추천",
            description = "핫플레이스를 찾고 있습니다",
            colorStart = Color(0xFF10B981),
            colorEnd = Color(0xFF14B8A6)
        )
    )

    var currentStep by remember { mutableStateOf(0) }
    var progress by remember { mutableStateOf(0) }
    var elapsedTimeSeconds by remember { mutableStateOf(0) }

    // 단계별 시간 배분 (총 시간의 비율)
    val stepDurations = listOf(0.3f, 0.3f, 0.25f, 0.15f) // 30%, 30%, 25%, 15%
    val stepTimeSeconds = estimatedTimeSeconds * stepDurations[currentStep]

    // Step animation - 실제 예상 시간 기반
    LaunchedEffect(estimatedTimeSeconds) {
        val stepIntervals = stepDurations.map { (estimatedTimeSeconds * it * 1000).toLong() }
        
        for (i in loadingSteps.indices) {
            currentStep = i
            delay(stepIntervals[i])
        }
        // 마지막 단계에서 대기
        currentStep = loadingSteps.size - 1
    }

    // Progress animation - 처음 90초는 빠르게, 이후는 천천히
    LaunchedEffect(estimatedTimeSeconds) {
        val fastPhaseSeconds = 90 // 처음 90초
        val fastPhaseProgress = 95 // 90초에 95%까지
        
        while (elapsedTimeSeconds < estimatedTimeSeconds) {
            delay(1000) // 1초마다 업데이트
            elapsedTimeSeconds++
            
            progress = if (elapsedTimeSeconds <= fastPhaseSeconds) {
                // 처음 90초: 빠르게 95%까지
                ((elapsedTimeSeconds.toFloat() / fastPhaseSeconds) * fastPhaseProgress).toInt()
            } else {
                // 90초 이후: 천천히 95%에서 99%까지
                val remainingTime = estimatedTimeSeconds - fastPhaseSeconds
                val remainingProgress = 99 - fastPhaseProgress
                val elapsed = elapsedTimeSeconds - fastPhaseSeconds
                (fastPhaseProgress + ((elapsed.toFloat() / remainingTime) * remainingProgress)).toInt().coerceAtMost(99)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Header Section
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 48.dp)
        ) {
            // Status Badge
            Card(
                modifier = Modifier.padding(bottom = 24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF06B6D4))
                            .padding(end = 8.dp)
                    ) {
                        // Pulsing effect
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Color(0xFF06B6D4).copy(alpha = pulseAlpha),
                                    CircleShape
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI 분석 중",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF374151)
                    )
                }
            }

            // Title
            Text(
                text = "맞춤 여행 코스 생성 중",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Subtitle
            Text(
                text = "AI가 분석 중입니다. 최대 ${estimatedTimeSeconds / 60}분 정도 소요될 수 있습니다",
                fontSize = 16.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }

        // Main Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column {
                // Gradient Header with Lottie Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(192.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    loadingSteps[currentStep].colorStart,
                                    loadingSteps[currentStep].colorEnd
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Background decorations
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .offset(x = 60.dp, y = (-40).dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .offset(x = (-50).dp, y = 40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    )

                    // Lottie Animation
                    Card(
                        modifier = Modifier.size(96.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.2f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            // Lottie Animation
                            val composition by rememberLottieComposition(
                                LottieCompositionSpec.RawRes(R.raw.sandy_loading)
                            )
                            val progress by animateLottieCompositionAsState(
                                composition = composition,
                                isPlaying = true,
                                iterations = LottieConstants.IterateForever,
                                speed = 1.0f
                            )

                            LottieAnimation(
                                composition = composition,
                                progress = { progress },
                                modifier = Modifier.size(72.dp)
                            )
                        }
                    }
                }

                // Content Section
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Step Info
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Transparent
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                loadingSteps[currentStep].colorStart,
                                                loadingSteps[currentStep].colorEnd
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = loadingSteps[currentStep].icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = loadingSteps[currentStep].title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )

                            // Progress indicators
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                repeat(loadingSteps.size) { index ->
                                    Box(
                                        modifier = Modifier
                                            .height(8.dp)
                                            .width(if (index == currentStep) 24.dp else 8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (index == currentStep)
                                                    Color(0xFF06B6D4)
                                                else
                                                    Color(0xFFE5E7EB)
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // Description
                    Text(
                        text = loadingSteps[currentStep].description,
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280),
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Progress Bar
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "진행률",
                                fontSize = 14.sp,
                                color = Color(0xFF6B7280)
                            )
                            Text(
                                text = "$progress%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF111827)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = progress / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF06B6D4),
                            trackColor = Color(0xFFF3F4F6)
                        )
                    }
                }
            }
        }

        // Bottom Info Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "150+",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF06B6D4)
                    )
                    Text(
                        text = "분석된 여행지",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "${travelDays * 24}시간",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF06B6D4)
                    )
                    Text(
                        text = "예상 여행 시간",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Footer
        Text(
            text = "설레일 AI가 당신만의 특별한 기차여행을 만들어드립니다",
            fontSize = 14.sp,
            color = Color(0xFF9CA3AF),
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingAiPreview() {
    LoadingAi()
}