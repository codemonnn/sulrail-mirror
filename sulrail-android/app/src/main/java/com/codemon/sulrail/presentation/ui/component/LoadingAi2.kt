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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.codemon.sulrail.R
import kotlinx.coroutines.delay

@Composable
fun LoadingAi2() {
    val phases = listOf(
        "여행 취향 분석",
        "최적 경로 계산",
        "숨은 명소 발굴",
        "완벽한 일정 완성"
    )

    var currentPhase by remember { mutableStateOf(0) }
    var dots by remember { mutableStateOf("") }

    // Phase animation
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            currentPhase = (currentPhase + 1) % phases.size
        }
    }

    // Dots animation
    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            dots = if (dots.length >= 3) "" else "$dots."
        }
    }

    // Animated particles
    val infiniteTransition = rememberInfiniteTransition(label = "particles")

    val particle1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "particle1"
    )

    val particle2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "particle2"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE0F7FA), // 연한 시안
                        Color(0xFFB2EBF2), // 중간 시안
                        Color(0xFF80DEEA)  // 진한 시안
                    )
                )
            )
    ) {
        // Animated background particles - 설레일 브랜드 컬러
        Box(
            modifier = Modifier
                .size(12.dp)
                .offset(x = 40.dp, y = 80.dp)
                .clip(CircleShape)
                .background(Color(0xFF00BCD4).copy(alpha = particle1Alpha))
        )

        Box(
            modifier = Modifier
                .size(8.dp)
                .offset(x = 320.dp, y = 160.dp)
                .clip(CircleShape)
                .background(Color(0xFF26C6DA).copy(alpha = particle2Alpha))
        )

        Box(
            modifier = Modifier
                .size(10.dp)
                .offset(x = 100.dp, y = 600.dp)
                .clip(CircleShape)
                .background(Color(0xFF4DD0E1).copy(alpha = particle1Alpha))
        )

        Box(
            modifier = Modifier
                .size(14.dp)
                .offset(x = 280.dp, y = 500.dp)
                .clip(CircleShape)
                .background(Color(0xFF00ACC1).copy(alpha = particle2Alpha))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo and Animation Area
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 64.dp)
            ) {
                // Main Lottie Container
                Box(
                    modifier = Modifier
                        .size(160.dp) // 크기 증가
                        .padding(bottom = 32.dp)
                ) {
                    // Glowing background
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF00BCD4).copy(alpha = glowAlpha),
                                        Color(0xFF26C6DA).copy(alpha = glowAlpha / 2),
                                        Color.Transparent
                                    )
                                ),
                                RoundedCornerShape(24.dp)
                            )
                    )

                    // Main container
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = Color(0xFF00BCD4).copy(alpha = 0.4f),
                                spotColor = Color(0xFF26C6DA).copy(alpha = 0.4f)
                            ),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.8f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            // Border gradient effect
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF00BCD4).copy(alpha = 0.1f),
                                                Color(0xFF26C6DA).copy(alpha = 0.1f)
                                            )
                                        )
                                    )
                            )

                            // Inner content area for Lottie
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp) // 패딩 줄여서 애니메이션 영역 확대
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                // Lottie Animation - 크기 대폭 증가
                                val composition by rememberLottieComposition(
                                    LottieCompositionSpec.RawRes(R.raw.location_loading)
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
                                    modifier = Modifier.size(120.dp) // 60dp에서 120dp로 2배 증가
                                )
                            }
                        }
                    }

                    // Floating mini icons - 설레일 컬러로 변경
                    Icon(
                        imageVector = Icons.Default.Train,
                        contentDescription = null,
                        tint = Color(0xFF00695C),
                        modifier = Modifier
                            .size(18.dp)
                            .offset(x = (-8).dp, y = (-8).dp)
                    )

                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFF004D40),
                        modifier = Modifier
                            .size(14.dp)
                            .offset(x = 130.dp, y = 16.dp)
                    )

                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF00838F),
                        modifier = Modifier
                            .size(14.dp)
                            .offset(x = (-8).dp, y = 130.dp)
                    )
                }

                // Title
                Text(
                    text = "AI 여행 큐레이터",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF004D40),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Subtitle
                Text(
                    text = "당신만을 위한 완벽한 기차여행을\n설계하고 있습니다",
                    fontSize = 16.sp,
                    color = Color(0xFF00695C),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }

            // Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color(0xFF00BCD4).copy(alpha = 0.3f)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.9f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Status indicator
                    Row(
                        modifier = Modifier.padding(bottom = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF00BCD4),
                                            Color(0xFF26C6DA)
                                        )
                                    )
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Color(0xFF00BCD4).copy(alpha = particle1Alpha),
                                        CircleShape
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "PROCESSING",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF00838F),
                            letterSpacing = 1.5.sp
                        )
                    }

                    // Current phase
                    Text(
                        text = phases[currentPhase],
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF004D40),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "잠시만 기다려주세요$dots",
                        fontSize = 14.sp,
                        color = Color(0xFF00695C),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )

                    // Progress dots
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        repeat(phases.size) { index ->
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index <= currentPhase) {
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFF00BCD4),
                                                    Color(0xFF26C6DA)
                                                )
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFB0BEC5),
                                                    Color(0xFFB0BEC5)
                                                )
                                            )
                                        }
                                    )
                                    .shadow(
                                        elevation = if (index <= currentPhase) 8.dp else 0.dp,
                                        shape = CircleShape,
                                        ambientColor = Color(0xFF00BCD4).copy(alpha = 0.4f)
                                    )
                            )
                        }
                    }

                    // Progress bar
                    LinearProgressIndicator(
                        progress = ((currentPhase + 1) / phases.size.toFloat()),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF00BCD4),
                        trackColor = Color(0xFFE0F2F1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Bottom decorative elements
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(top = 24.dp)
            ) {
                // Smart
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.size(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF00BCD4).copy(alpha = 0.2f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFF00BCD4))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Smart",
                        fontSize = 12.sp,
                        color = Color(0xFF004D40)
                    )
                }

                // Fast
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.size(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF26C6DA).copy(alpha = 0.2f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFF26C6DA))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Fast",
                        fontSize = 12.sp,
                        color = Color(0xFF004D40)
                    )
                }

                // Perfect
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.size(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF4DD0E1).copy(alpha = 0.2f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFF4DD0E1))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Perfect",
                        fontSize = 12.sp,
                        color = Color(0xFF004D40)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingAi2Preview() {
    LoadingAi2()
}