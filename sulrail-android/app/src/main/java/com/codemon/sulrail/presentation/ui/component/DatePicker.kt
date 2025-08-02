package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.codemon.sulrail.R
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun DatePickerModal(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, String, String) -> Unit,
    initialYearMonth: YearMonth = YearMonth.now(),
    selectedDate: LocalDate? = null
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            DatePickerContent(
                initialYearMonth = initialYearMonth,
                selectedDate = selectedDate,
                onConfirm = { date, amPm, hour ->
                    onConfirm(date, amPm, hour)
                    onDismiss()
                },
                onCancel = onDismiss
            )
        }
    }
}

@Composable
private fun DatePickerContent(
    modifier: Modifier = Modifier,
    initialYearMonth: YearMonth = YearMonth.now(),
    selectedDate: LocalDate? = null,
    onConfirm: (LocalDate, String, String) -> Unit,
    onCancel: () -> Unit = {}
) {
    var currentYearMonth by remember { mutableStateOf(initialYearMonth) }
    var tempSelectedDate by remember { mutableStateOf(selectedDate) }
    var selectedAmPm by remember { mutableStateOf("오전") }
    var selectedHour by remember { mutableStateOf("09") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        MonthNavigationHeader(
            yearMonth = currentYearMonth,
            onPreviousMonth = { currentYearMonth = currentYearMonth.minusMonths(1) },
            onNextMonth = { currentYearMonth = currentYearMonth.plusMonths(1) }
        )

        Spacer(modifier = Modifier.height(16.dp))
        WeekdayHeader()
        Spacer(modifier = Modifier.height(8.dp))

        CalendarGrid(
            yearMonth = currentYearMonth,
            selectedDate = tempSelectedDate,
            onDateSelected = { date ->
                tempSelectedDate = date
                if (date.year != currentYearMonth.year || date.month != currentYearMonth.month) {
                    currentYearMonth = YearMonth.of(date.year, date.month)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        TimePickerWheel(
            selectedAmPm = selectedAmPm,
            selectedHour = selectedHour,
            onAmPmSelected = { selectedAmPm = it },
            onHourSelected = { selectedHour = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(onClick = onCancel) {
                Text(
                    text = stringResource(R.string.cancel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = {
                if (tempSelectedDate != null) {
                    onConfirm(tempSelectedDate!!, selectedAmPm, selectedHour)
                }
            }) {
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
            text = yearMonth.format(DateTimeFormatter.ofPattern("yy년 MM월")),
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

@Composable
private fun CalendarGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit
) {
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
        items(allDays) { date ->
            val isSelected = date == selectedDate
            CalendarDay(
                date = date,
                isCurrentMonth = date.month == yearMonth.month,
                isSelected = isSelected,
                onClick = { onDateSelected(date) }
            )
        }
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = Modifier
            .height(40.dp)
            .fillMaxWidth()
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TimePickerWheel(
    selectedAmPm: String,
    selectedHour: String,
    onAmPmSelected: (String) -> Unit,
    onHourSelected: (String) -> Unit
) {
    val amPmOptions = listOf("오전", "오후")
    val hourOptions = (1..12).map { String.format("%02d", it) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WheelColumn(
            items = amPmOptions,
            selectedItem = selectedAmPm,
            onItemSelected = onAmPmSelected,
            label = "오전/오후"
        )

        WheelColumn(
            items = hourOptions,
            selectedItem = selectedHour,
            onItemSelected = onHourSelected,
            label = "시"
        )
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    label: String
) {
    val listState = rememberLazyListState()

    // 중앙 항목 자동 선택
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val visibleItems = layoutInfo.visibleItemsInfo
                if (visibleItems.isEmpty()) return@collect

                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2

                val closestItem = visibleItems.minByOrNull { item ->
                    val itemCenter = item.offset + item.size / 2
                    kotlin.math.abs(itemCenter - viewportCenter)
                }

                closestItem?.let {
                    val index = it.index
                    if (index in items.indices && items[index] != selectedItem) {
                        onItemSelected(items[index])
                    }
                }
            }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = Color.Gray)

        Box(
            modifier = Modifier
                .height(100.dp)
                .width(80.dp)
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items) { item ->
                    val isSelected = item == selectedItem
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun DatePickerPreview() {
    var showDialog by remember { mutableStateOf(true) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedAmPm by remember { mutableStateOf<String?>(null) }
    var selectedHour by remember { mutableStateOf<String?>(null) }

    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            if (showDialog) {
                DatePickerModal(
                    isVisible = true,
                    onDismiss = { showDialog = false },
                    onConfirm = { date, amPm, hour ->
                        selectedDate = date
                        selectedAmPm = amPm
                        selectedHour = hour
                        showDialog = false
                    },
                    selectedDate = selectedDate
                )
            }
        }
    }
}