package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 왼쪽 세로선이 있는 섹션 타이틀 컴포넌트
 * 설레일 앱의 일관된 타이틀 스타일을 제공합니다.
 */
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    lineWidth: Dp = 4.dp,
    lineHeight: Dp = 20.dp,
    spacing: Dp = 12.dp,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 왼쪽 세로선
        Box(
            modifier = Modifier
                .width(lineWidth)
                .height(lineHeight)
                .background(
                    color = lineColor,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(lineWidth / 2)
                )
        )

        Spacer(modifier = Modifier.width(spacing))

        // 타이틀 텍스트
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.weight(1f)
        )

        // 오른쪽 컨텐츠
        trailingContent?.invoke()
    }
}

/**
 * 기차 여행 테마에 특화된 섹션 타이틀 변형
 */
@Composable
fun TrainSectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    SectionTitle(
        title = title,
        modifier = modifier,
        lineColor = MaterialTheme.colorScheme.primary,
        textColor = MaterialTheme.colorScheme.onSurface,
        lineWidth = 4.dp,
        lineHeight = 24.dp,
        spacing = 14.dp
    )
}

