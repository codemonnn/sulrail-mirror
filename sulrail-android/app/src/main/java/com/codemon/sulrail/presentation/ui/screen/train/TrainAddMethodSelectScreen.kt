package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.theme.primaryLight

@Composable
fun TrainAddMethodSelectScreen(
    scheduleId: Long,
    onAiRecommendationClick: (Long) -> Unit = {},
    onManualAddClick: (Long) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 상단 섹션 - AI 기차 일정 추천 받기
        TrainAddMethodSection(
            modifier = Modifier.weight(1f),
            title = "AI 기차 일정 추천 받기",
            subtitle = "인공지능이 최적의 기차 일정을 추천해드려요",
            icon = Icons.Default.AutoAwesome,
            backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            iconColor = primaryLight,
            onClick = { onAiRecommendationClick(scheduleId) }
        )

        // 구분선
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        )

        // 하단 섹션 - 직접 기차 일정 추가하기
        TrainAddMethodSection(
            modifier = Modifier.weight(1f),
            title = "직접 기차 일정 추가하기",
            subtitle = "원하는 기차를 직접 검색하여 추가해보세요",
            icon = Icons.Default.Search,
            backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            iconColor = MaterialTheme.colorScheme.primary,
            onClick = { onManualAddClick(scheduleId) }
        )
    }
}

@Composable
private fun TrainAddMethodSection(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 아이콘
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = iconColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 제목
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 부제목
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrainAddMethodSelectScreenPreview() {
    SulrailTheme {
        TrainAddMethodSelectScreen(scheduleId = 1L)
    }
}