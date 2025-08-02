package com.codemon.sulrail.presentation.ui.component.travel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme

/**
 * 빈 일정 상태 카드 컴포넌트
 * 계획된 일정이 없을 때 표시되는 카드 형태의 UI
 */
@Composable
fun EmptyScheduleCard(
    onCreateScheduleClick: () -> Unit,
    onAiRecommendationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .drawBehind {
                val strokeWidth = 2.dp.toPx()
                val dashWidth = 8.dp.toPx()
                val dashGap = 6.dp.toPx()
                val cornerRadius = 16.dp.toPx()
                val borderColor = androidx.compose.ui.graphics.Color(0xFF9E9E9E).copy(alpha = 0.6f)
                
                drawRoundRect(
                    color = borderColor,
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(dashWidth, dashGap),
                            phase = 0f
                        )
                    ),
                    cornerRadius = CornerRadius(cornerRadius)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 기차 아이콘
            Icon(
                painter = painterResource(id = R.drawable.ic_train_fill),
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "계획된 일정이 없습니다",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "새로운 기차 여행을 계획하고\n특별한 추억을 만들어보세요!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCreateScheduleClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "직접 일정 생성하기",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = onAiRecommendationClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "AI 코스 추천 받기",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyScheduleCardPreview() {
    SulrailTheme {
        EmptyScheduleCard(
            onCreateScheduleClick = {},
            onAiRecommendationClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun EmptyScheduleCardWidePreview() {
    SulrailTheme {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            EmptyScheduleCard(
                onCreateScheduleClick = {},
                onAiRecommendationClick = {}
            )
        }
    }
}