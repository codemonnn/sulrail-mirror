package com.codemon.sulrail.presentation.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.codemon.sulrail.R

@Composable
fun Loading(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 300.dp
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.train1)
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size)
        )
    }
}

@Composable
fun TravelInfoPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF0F8FF),
                        Color(0xFFE6F3FF)
                    )
                )
            )
//            .background(ThirdColor)
//            .background(White)
//            .background(PrimaryColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Lottie Animation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            contentAlignment = Alignment.Center
        ) {
            Loading(size = 400.dp)
        }

        // Title
        Text(
            text = "당신만의 특별한\n" +
                    "기차 여행 코스 생성 중",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(60.dp))

        AnimatedProgressTexts()

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun AnimatedProgressTexts() {
    val progressItems = listOf(
        ProgressItem(
            text = "여행지 정보 수집 중..",
            icon = Icons.Default.LocationOn,
            color = Color(0xFFE53E3E) // 빨간색 - 위치
        ),
        ProgressItem(
            text = "최적 경로 계산 중..",
            icon = Icons.Default.Route,
            color = Color(0xFF38A169) // 초록색 - 경로
        ),
        ProgressItem(
            text = "맞춤 정보 탐색 중...",
            icon = Icons.Default.Search,
            color = Color(0xFF3182CE) // 파란색 - 검색
        ),
        ProgressItem(
            text = "개인 맞춤 일정 생성 중..",
            icon = Icons.Default.Schedule,
            color = Color(0xFFEA580C)
        )
    )

    var currentIndex by remember { mutableIntStateOf(0) }
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            // 전체 사이클: 나타나기 -> 유지 -> 사라지기 -> 대기
            for (i in progressItems.indices) {
                currentIndex = i
                isVisible = true
                delay(1000) // 각 텍스트 표시 시간
            }
            isVisible = false
            delay(1000) // 전체 사라진 후 대기 시간
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(300),
        label = "textAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            progressItems.forEachIndexed { index, item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .alpha(
                            if (index <= currentIndex && isVisible) alpha else 0f
                        )
                ) {
                    // 아이콘 위치를 고정하기 위한 공간
                    Box(
                        modifier = Modifier.width(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = item.color,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

data class ProgressItem(
    val text: String,
    val icon: ImageVector,
    val color: Color
)

@Preview
@Composable
private fun TravelInfoPagePreview() {
    SulrailTheme {
        TravelInfoPage()
    }
}