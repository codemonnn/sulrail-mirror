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
 * 단일 날짜 선택을 위한 모달 다이얼로그
 */
@Composable
fun CustomSingleDatePickerModal(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    initialYearMonth: YearMonth = YearMonth.now(),
    selectedDate: LocalDate? = null,
    minDate: LocalDate? = null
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
            CustomSingleDatePickerContent(
                initialYearMonth = initialYearMonth,
                selectedDate = selectedDate,
                minDate = minDate,
                onConfirm = { date ->
                    onDateSelected(date)
                    onDismiss()
                },
                onCancel = onDismiss
            )
        }
    }
}

@Composable
private fun CustomSingleDatePickerContent(
    modifier: Modifier = Modifier,
    initialYearMonth: YearMonth = YearMonth.now(),
    selectedDate: LocalDate? = null,
    minDate: LocalDate? = null,
    onConfirm: (LocalDate) -> Unit = {},
    onCancel: () -> Unit = {}
) {
    var currentYearMonth by remember { mutableStateOf(initialYearMonth) }
    var tempSelectedDate by remember { mutableStateOf(selectedDate) }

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
        SingleDateCalendarGrid(
            yearMonth = currentYearMonth,
            selectedDate = tempSelectedDate,
            minDate = minDate,
            onDateSelected = { date ->
                // 다른 달 날짜 선택 시 해당 달로 자동 이동
                if (date.year != currentYearMonth.year || date.month != currentYearMonth.month) {
                    currentYearMonth = YearMonth.of(date.year, date.month)
                }
                
                // 최소 날짜 검증
                if (minDate == null || !date.isBefore(minDate)) {
                    tempSelectedDate = date
                }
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
            
            TextButton(
                onClick = { 
                    tempSelectedDate?.let { onConfirm(it) }
                },
                enabled = tempSelectedDate != null
            ) {
                Text(
                    text = stringResource(R.string.ok),
                    color = if (tempSelectedDate != null) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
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
 * 단일 날짜 선택용 캘린더 그리드 - 42개(6주×7일) 날짜를 그리드로 표시
 */
@Composable
private fun SingleDateCalendarGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate?,
    minDate: LocalDate?,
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
            SingleCalendarDay(
                date = date,
                isCurrentMonth = date.month == yearMonth.month,
                isSelected = date == selectedDate,
                isEnabled = minDate == null || !date.isBefore(minDate),
                onClick = { onDateSelected(date) }
            )
        }
    }
}

/**
 * 개별 날짜 셀 - 단일 선택용
 */
@Composable
private fun SingleCalendarDay(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    // 상태 변경 시에만 색상/모양 재계산
    val textColor = when {
        !isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
        isSelected -> MaterialTheme.colorScheme.onPrimary
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    Box(
        modifier = Modifier
            .height(40.dp)
            .fillMaxWidth()
            .clickable(enabled = isEnabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // 선택된 날짜는 원형 배경으로 강조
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

@Preview(showBackground = true)
@Composable
private fun CustomSingleDatePickerPreview() {
    SulrailTheme {
        var showModal by remember { mutableStateOf(true) }
        var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            CustomSingleDatePickerModal(
                isVisible = showModal,
                onDismiss = { showModal = false },
                onDateSelected = { date ->
                    selectedDate = date
                },
                selectedDate = selectedDate,
                minDate = LocalDate.now()
            )
        }
    }
}