package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.theme.primaryLight

enum class SelectionType {
    SCHEDULE, TRAIN, PLACE
}

data class SelectionContent(
    val recommendationTitle: String,
    val recommendationSubtitle: String,
    val manualTitle: String,
    val manualSubtitle: String
)

@Composable
fun MethodSelectScreen(
    type: SelectionType,
    scheduleId: Long,
    onRecommendationClick: (Long) -> Unit = {},
    onManualClick: (Long) -> Unit = {}
) {
    val content = getSelectionContent(type)
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 상단 섹션 - 추천 받기
        MethodSelectSection(
            modifier = Modifier.weight(1f),
            title = content.recommendationTitle,
            subtitle = content.recommendationSubtitle,
            icon = Icons.Default.AutoAwesome,
            backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            iconColor = primaryLight,
            onClick = { onRecommendationClick(scheduleId) }
        )

        // 구분선
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        )

        // 하단 섹션 - 직접 추가하기
        MethodSelectSection(
            modifier = Modifier.weight(1f),
            title = content.manualTitle,
            subtitle = content.manualSubtitle,
            icon = Icons.Default.Search,
            backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            iconColor = MaterialTheme.colorScheme.primary,
            onClick = { onManualClick(scheduleId) }
        )
    }
}

fun getSelectionContent(type: SelectionType): SelectionContent {
    return when (type) {
        SelectionType.SCHEDULE -> SelectionContent(
            recommendationTitle = "AI 일정 추천 받기",
            recommendationSubtitle = "설레일이 최적의 여행 코스를 계획해드려요",
            manualTitle = "직접 일정 계획하기",
            manualSubtitle = "원하는 대로 직접 여행 일정을 계획해보세요"
        )
        SelectionType.TRAIN -> SelectionContent(
            recommendationTitle = "기차 일정 추천 받기",
            recommendationSubtitle = "설레일이 최적의 기차 일정을 추천해드려요",
            manualTitle = "직접 기차 일정 추가하기",
            manualSubtitle = "원하는 기차를 직접 검색하여 추가해보세요"
        )
        SelectionType.PLACE -> SelectionContent(
            recommendationTitle = "장소 추천 받기",
            recommendationSubtitle = "설레일이 최적의 방문지를 추천해드려요",
            manualTitle = "직접 장소 추가하기",
            manualSubtitle = "원하는 장소를 직접 검색하여 추가해보세요"
        )
    }
}

@Composable
private fun MethodSelectSection(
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
                    if (icon == Icons.Default.AutoAwesome) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_only),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp)
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = iconColor
                        )
                    }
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
fun MethodSelectScreenSchedulePreview() {
    SulrailTheme {
        MethodSelectScreen(
            type = SelectionType.SCHEDULE,
            scheduleId = 1L
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MethodSelectScreenTrainPreview() {
    SulrailTheme {
        MethodSelectScreen(
            type = SelectionType.TRAIN,
            scheduleId = 1L
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MethodSelectScreenPlacePreview() {
    SulrailTheme {
        MethodSelectScreen(
            type = SelectionType.PLACE,
            scheduleId = 1L
        )
    }
}