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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.codemon.sulrail.R
import java.time.LocalDate
import java.time.YearMonth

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
                contentDescription = "Previous Month",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = "${yearMonth.year}년 ${yearMonth.monthValue}월",
            style = MaterialTheme.typography.titleMedium
        )
        IconButton(onClick = onNextMonth) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back_fill),
                contentDescription = "Next Month",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(180f)
            )
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val daysOfWeek = listOf("일", "월", "화", "수", "목", "금", "토")
    Row(modifier = Modifier.fillMaxWidth()) {
        daysOfWeek.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val maxSelectableDate = today.plusDays(6)
    val firstDayOfMonth = yearMonth.atDay(1)
    val lastDayOfMonth = yearMonth.atEndOfMonth()
    val days = mutableListOf<LocalDate>()

    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    repeat(firstDayOfWeek) { days.add(firstDayOfMonth.minusDays((firstDayOfWeek - it).toLong())) }

    for (day in 1..lastDayOfMonth.dayOfMonth) {
        days.add(yearMonth.atDay(day))
    }

    val remaining = 7 - (days.size % 7)
    if (remaining < 7) {
        repeat(remaining) { days.add(lastDayOfMonth.plusDays((it + 1).toLong())) }
    }

    LazyVerticalGrid(columns = GridCells.Fixed(7)) {
        items(days) { date ->
            val isSelected = date == selectedDate
            val isCurrentMonth = date.month == yearMonth.month
            val isSelectable = isCurrentMonth && date >= today && date <= maxSelectableDate
            val isDisabled = date < today || date > maxSelectableDate
            
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .padding(2.dp)
                    .background(
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable(enabled = isSelectable) { onDateSelected(date) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    color = when {
                        !isCurrentMonth -> Color.Gray
                        isDisabled -> Color.LightGray
                        else -> Color.Unspecified
                    },
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun DatePickerModal(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, String, Int) -> Unit,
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
            (LocalView.current.parent as DialogWindowProvider)?.window?.setDimAmount(0.2f)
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
    onConfirm: (LocalDate, String, Int) -> Unit,
    onCancel: () -> Unit = {}
) {
    var currentYearMonth by remember { mutableStateOf(initialYearMonth) }
    var tempSelectedDate by remember { mutableStateOf(selectedDate) }
    var selectedAmPm by remember { mutableStateOf("오전") }
    var selectedHour by remember { mutableStateOf(9) }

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
            TextButton(onClick = onCancel) {
                Text(
                    text = stringResource(R.string.cancel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            TextButton(onClick = {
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
fun TimePickerWheel(
    selectedAmPm: String,
    selectedHour: Int,
    onAmPmSelected: (String) -> Unit,
    onHourSelected: (Int) -> Unit
) {
    val amPmOptions = listOf("오전", "오후")
    val hourOptions = (1..12).toList()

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
private fun <T> WheelColumn(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    label: String
) {
    val listState = rememberLazyListState()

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
                            text = item.toString(),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
