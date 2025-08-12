package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.primaryLight
import java.util.*

/**
 * 스케줄 화면에서 사용하는 날짜 선택 헤더 컴포넌트
 * 이전/다음 날 네비게이션과 현재 날짜 표시 기능 제공
 */
@Composable
fun DateSelectorHeader(
    currentDay: Int,
    totalDays: Int,
    startDate: String,
    currentDayIndex: Int,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = primaryLight),
        shape = RoundedCornerShape(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPreviousDay,
                enabled = currentDay > 1
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_left_fill),
                    contentDescription = "이전 날",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val formattedDate = formatDateString(startDate, currentDayIndex)
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            IconButton(
                onClick = onNextDay,
                enabled = currentDay < totalDays
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right_fill),
                    contentDescription = "다음 날",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

/**
 * 날짜 형식 변환 함수
 * "yyyy.mm.dd" 형식의 시작 날짜에 dayOffset을 더해서 "mm월dd일(요일)" 형식으로 변환
 */
private fun formatDateString(startDate: String, dayOffset: Int): String {
    return try {
        val parts = startDate.split(".")
        if (parts.size >= 3) {
            val year = parts[0].toInt()
            val month = parts[1].toInt()
            val day = parts[2].toInt()
            
            val calendar = Calendar.getInstance()
            calendar.set(year, month - 1, day)
            calendar.add(Calendar.DAY_OF_MONTH, dayOffset)
            
            val dayOfWeek = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "일요일"
                Calendar.MONDAY -> "월요일"
                Calendar.TUESDAY -> "화요일"
                Calendar.WEDNESDAY -> "수요일"
                Calendar.THURSDAY -> "목요일"
                Calendar.FRIDAY -> "금요일"
                Calendar.SATURDAY -> "토요일"
                else -> ""
            }
            
            "${calendar.get(Calendar.MONTH) + 1}월${calendar.get(Calendar.DAY_OF_MONTH)}일($dayOfWeek)"
        } else {
            startDate
        }
    } catch (e: Exception) {
        startDate
    }
}