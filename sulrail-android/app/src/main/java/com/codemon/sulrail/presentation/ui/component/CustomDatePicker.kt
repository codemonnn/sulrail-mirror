package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * 날짜 범위를 나타내는 데이터 클래스
 */
data class DateRange(
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null
)

/**
 * 날짜 범위 선택을 위한 모달 다이얼로그
 */
@Composable
fun CustomDatePickerModal(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onDateRangeSelected: (DateRange) -> Unit,
    initialYearMonth: YearMonth = YearMonth.now(),
    selectedDateRange: DateRange = DateRange()
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            (LocalView.current.parent as DialogWindowProvider)?.window?.setDimAmount(0.2f)
            CustomDatePickerContent(
                initialYearMonth = initialYearMonth,
                onDateRangeSelected = onDateRangeSelected,
                selectedDateRange = selectedDateRange,
                onConfirm = { dateRange ->
                    onDateRangeSelected(dateRange)
                    onDismiss()
                },
                onCancel = onDismiss
            )
        }
    }
}

@Composable
private fun CustomDatePickerContent(
    modifier: Modifier = Modifier,
    initialYearMonth: YearMonth = YearMonth.now(),
    onDateRangeSelected: (DateRange) -> Unit = {},
    selectedDateRange: DateRange = DateRange(),
    onConfirm: (DateRange) -> Unit = {},
    onCancel: () -> Unit = {}
) {
    var currentYearMonth by remember { mutableStateOf(initialYearMonth) }
    var tempDateRange by remember { mutableStateOf(selectedDateRange) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // 년월 네비게이션 헤더
        MonthNavigationHeader(
            yearMonth = currentYearMonth,
            onPreviousMonth = { 
                currentYearMonth = currentYearMonth.minusMonths(1) 
            },
            onNextMonth = { 
                currentYearMonth = currentYearMonth.plusMonths(1) 
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 요일 헤더
        WeekdayHeader()
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 캘린더 그리드
        CalendarGrid(
            yearMonth = currentYearMonth,
            selectedDateRange = tempDateRange,
            onDateSelected = { date ->
                // 다른 달 날짜 선택 시 해당 달로 자동 이동
                if (date.year != currentYearMonth.year || date.month != currentYearMonth.month) {
                    currentYearMonth = YearMonth.of(date.year, date.month)
                }
                
                // 날짜 범위 선택 로직: 시작일 -> 종료일 -> 범위 내 날짜는 새 종료일, 범위 밖 날짜는 새 시작일
                tempDateRange = when {
                    tempDateRange.startDate == null -> {
                        DateRange(startDate = date)
                    }
                    tempDateRange.endDate == null -> {
                        val start = tempDateRange.startDate!!
                        if (date.isBefore(start)) {
                            DateRange(startDate = date)
                        } else {
                            DateRange(startDate = start, endDate = date)
                        }
                    }
                    else -> {
                        val start = tempDateRange.startDate!!
                        val end = tempDateRange.endDate!!
                        
                        // 새로 선택한 날짜가 기존 범위 내에 있는지 확인
                        if (date.isAfter(start) && date.isBefore(end)) {
                            // 범위 내 날짜: 새로운 종료일로 설정
                            DateRange(startDate = start, endDate = date)
                        } else {
                            // 범위 밖 날짜: 새로운 시작일로 설정
                            DateRange(startDate = date)
                        }
                    }
                }
                onDateRangeSelected(tempDateRange)
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 버튼 영역
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text(
                    text = stringResource(R.string.cancel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            TextButton(onClick = { onConfirm(tempDateRange) }) {
                Text(
                    text = stringResource(R.string.ok),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MonthNavigationHeader(
    yearMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back_fill),
                contentDescription = "이전 달",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Text(
            text = yearMonth.format(DateTimeFormatter.ofPattern("yyyy년 MM월")),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        
        IconButton(onClick = onNextMonth) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back_fill),
                contentDescription = "다음 달",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(180f)
            )
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val weekdays = listOf("일", "월", "화", "수", "목", "금", "토")
    
    Row(modifier = Modifier.fillMaxWidth()) {
        weekdays.forEach { weekday ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = weekday,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * 캘린더 그리드 - 42개(6주×7일) 날짜를 그리드로 표시
 */
@Composable
private fun CalendarGrid(
    yearMonth: YearMonth,
    selectedDateRange: DateRange,
    onDateSelected: (LocalDate) -> Unit
) {
    // 월이 바뀔 때만 날짜 계산
    val allDays = remember(yearMonth) {
        val firstDayOfMonth = yearMonth.atDay(1)
        val lastDayOfMonth = yearMonth.atEndOfMonth()
        val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
        
        val previousMonth = yearMonth.minusMonths(1)
        val daysFromPreviousMonth = (0 until firstDayOfWeek).map {
            previousMonth.atEndOfMonth().minusDays((firstDayOfWeek - 1 - it).toLong())
        }
        
        val daysInCurrentMonth = (1..lastDayOfMonth.dayOfMonth).map {
            yearMonth.atDay(it)
        }
        
        // 6주 42개 셀을 맞추기 위한 다음 달 날짜들
        val totalCells = 42
        val remainingCells = totalCells - daysFromPreviousMonth.size - daysInCurrentMonth.size
        val daysFromNextMonth = (1..remainingCells).map {
            yearMonth.plusMonths(1).atDay(it)
        }
        
        daysFromPreviousMonth + daysInCurrentMonth + daysFromNextMonth
    }
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        items(
            items = allDays,
            key = { date -> "${date.year}-${date.month}-${date.dayOfMonth}" }
        ) { date ->
            CalendarDay(
                date = date,
                isCurrentMonth = date.month == yearMonth.month,
                isSelected = isDateSelected(date, selectedDateRange),
                isInRange = isDateInRange(date, selectedDateRange),
                isStartDate = date == selectedDateRange.startDate,
                isEndDate = date == selectedDateRange.endDate,
                onClick = { onDateSelected(date) }
            )
        }
    }
}

/**
 * 개별 날짜 셀 - 선택 상태에 따라 다른 스타일 적용
 */
@Composable
private fun CalendarDay(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    isInRange: Boolean,
    isStartDate: Boolean,
    isEndDate: Boolean,
    onClick: () -> Unit
) {
    val today = LocalDate.now()
    val isPastDate = date.isBefore(today)
    val isClickable = isCurrentMonth && !isPastDate
    
    // 상태 변경 시에만 색상/모양 재계산
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isPastDate -> Color.LightGray
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    val backgroundColor = when {
        isInRange || isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        else -> Color.Transparent
    }
    
    val backgroundShape = remember(isStartDate, isEndDate, isInRange) {
        when {
            isStartDate && isEndDate -> RoundedCornerShape(20.dp)
            isStartDate -> RoundedCornerShape(
                topStart = 20.dp,
                bottomStart = 20.dp,
                topEnd = 0.dp,
                bottomEnd = 0.dp
            )
            isEndDate -> RoundedCornerShape(
                topStart = 0.dp,
                bottomStart = 0.dp,
                topEnd = 20.dp,
                bottomEnd = 20.dp
            )
            isInRange -> RoundedCornerShape(0.dp)
            else -> RoundedCornerShape(0.dp)
        }
    }
    
    Box(
        modifier = Modifier
            .height(40.dp)
            .fillMaxWidth()
            .background(color = backgroundColor, shape = backgroundShape)
            .clickable(enabled = isClickable) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // 시작일/종료일은 원형 배경으로 강조
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 날짜가 시작일 또는 종료일인지 확인
 */
private fun isDateSelected(date: LocalDate, dateRange: DateRange): Boolean {
    return date == dateRange.startDate || date == dateRange.endDate
}

/**
 * 날짜가 선택된 범위 안에 있는지 확인 (시작일과 종료일 제외)
 */
private fun isDateInRange(date: LocalDate, dateRange: DateRange): Boolean {
    val start = dateRange.startDate
    val end = dateRange.endDate
    
    return if (start != null && end != null) {
        date.isAfter(start) && date.isBefore(end)
    } else false
}


@Preview(showBackground = true)
@Composable
private fun CustomDatePickerPreview() {
    SulrailTheme {
        var showModal by remember { mutableStateOf(true) }
        var selectedRange by remember { mutableStateOf(DateRange()) }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            CustomDatePickerModal(
                isVisible = showModal,
                onDismiss = { showModal = false },
                onDateRangeSelected = { range ->
                    selectedRange = range
                },
                selectedDateRange = selectedRange
            )
        }
    }
}