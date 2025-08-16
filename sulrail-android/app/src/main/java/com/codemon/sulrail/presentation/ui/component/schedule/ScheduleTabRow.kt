package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleTab

/**
 * "내 여행" / "동행" 탭을 표시하는 컴포넌트
 * Material3 디자인 가이드라인을 따르는 커스텀 탭
 */
@Composable
fun ScheduleTabRow(
    currentTab: ScheduleTab,
    onTabSelected: (ScheduleTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF5F5F5),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 내 여행 탭
            TabItem(
                text = "내 여행",
                isSelected = currentTab == ScheduleTab.MY_TRAVEL,
                onClick = { onTabSelected(ScheduleTab.MY_TRAVEL) },
                modifier = Modifier.weight(1f)
            )
            
            // 동행 탭
            TabItem(
                text = "동행",
                isSelected = currentTab == ScheduleTab.COMPANION,
                onClick = { onTabSelected(ScheduleTab.COMPANION) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TabItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) {
                    Color.White
                } else {
                    Color.Transparent
                }
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) {
                Color(0xFF1F2937)
            } else {
                Color(0xFF6B7280)
            }
        )
    }
}