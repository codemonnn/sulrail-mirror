package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.train.TrainStation
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.DatePickerModal

@Composable
fun TrainSelectScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToTrainPick: (Map<String, String?>) -> Unit = {},
    viewModel: TrainSelectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    val stationList = uiState.stations

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "기차 추가",
                onNavigationClick = onNavigateBack
            )
        },
        bottomBar = {
            Button(
                onClick = { onNavigateToTrainPick(viewModel.getNavigationParameters()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("열차 조회하기")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(12.dp)
                .fillMaxSize()
        ) {
            // 출발역/도착역 선택 카드
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // 출발역 섹션
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "출발역",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        val departureStationList = stationList
                            .filter { it != uiState.arrival }
                            .sortedBy { it.stationName }
                        LocationBoxWithBottomSheet(
                            selectedStation = uiState.departure,
                            stationList = departureStationList,
                            onStationSelected = { viewModel.setDeparture(it) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 교체 버튼 - 선택 버튼들의 중앙에 위치
                    Box(
                        modifier = Modifier
                            .padding(top = 32.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { viewModel.swapStations() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⇄", color = Color.White, fontSize = 16.sp)
                    }

                    // 도착역 섹션
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "도착역",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        val arrivalStationList = stationList
                            .filter { it != uiState.departure }
                            .sortedBy { it.stationName }
                        LocationBoxWithBottomSheet(
                            selectedStation = uiState.arrival,
                            stationList = arrivalStationList,
                            onStationSelected = { viewModel.setArrival(it) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            // 날짜 선택 카드
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (uiState.selectedDate != null) "선택된 날짜" else "날짜를 선택해주세요",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Button(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.selectedDate != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = uiState.formattedDateTime,
                            color = if (uiState.selectedDate != null) Color.White
                                   else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (showDatePicker) {
                DatePickerModal(
                    isVisible = true,
                    onDismiss = { showDatePicker = false },
                    onConfirm = { date, amPm, hour ->
                        viewModel.setDateTime(date, amPm, hour)
                        showDatePicker = false
                    },
                    selectedDate = uiState.selectedDate
                )
            }

        }
    }
}

/**
 * 기차역 선택 박스
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LocationBoxWithBottomSheet(
    selectedStation: TrainStation?,
    stationList: List<TrainStation>,
    onStationSelected: (TrainStation) -> Unit,
    modifier: Modifier = Modifier
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }
    var expandedSections by remember { mutableStateOf(setOf<String>()) }

    val groupedStations = stationList
        .sortedBy { it.stationName }
        .groupBy { initialConsonant(it.stationName) }
        .toSortedMap()

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = bottomSheetState,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "기차역 선택",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                LazyColumn(
                    modifier = Modifier.heightIn(max = 500.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    groupedStations.forEach { (consonant, stations) ->
                        item {
                            ExpandableSection(
                                consonant = consonant,
                                stations = stations,
                                isExpanded = consonant in expandedSections,
                                onToggle = {
                                    expandedSections = if (consonant in expandedSections) {
                                        expandedSections - consonant
                                    } else {
                                        expandedSections + consonant
                                    }
                                },
                                onStationSelected = { station ->
                                    onStationSelected(station)
                                    showSheet = false
                                }
                            )
                        }
                    }
                    
                    // 하단 여백
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier
            .height(48.dp)
            .clickable { showSheet = true },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selectedStation == null) MaterialTheme.colorScheme.surfaceVariant 
                           else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = selectedStation?.stationName ?: "선택",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selectedStation == null) FontWeight.Normal else FontWeight.Medium,
                    color = if (selectedStation == null) MaterialTheme.colorScheme.onSurfaceVariant 
                           else MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ExpandableSection(
    consonant: String,
    stations: List<TrainStation>,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onStationSelected: (TrainStation) -> Unit
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "rotation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
    ) {
        Column {
            // 섹션 헤더 (토글 버튼)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$consonant (${stations.size}개)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = if (isExpanded) "접기" else "펼치기",
                        modifier = Modifier.rotate(rotationAngle),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            
            // 확장 가능한 역 목록
            if (isExpanded) {
                stations.forEach { station ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStationSelected(station) },
                        color = Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = station.stationName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    // 역 사이 구분선 (마지막 역 제외)
                    if (station != stations.last()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    }
                }
                
                // 하단 여백
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/**
 * 기차역 자음 순으로 분리
 */
fun initialConsonant(text: String): String {
    val first = text.firstOrNull() ?: return ""
    return when (first) {
        in '가'..'깋' -> "ㄱ"
        in '나'..'닣' -> "ㄴ"
        in '다'..'딯' -> "ㄷ"
        in '라'..'맇' -> "ㄹ"
        in '마'..'밓' -> "ㅁ"
        in '바'..'빟' -> "ㅂ"
        in '사'..'싷' -> "ㅅ"
        in '아'..'잏' -> "ㅇ"
        in '자'..'찧' -> "ㅈ"
        in '차'..'칳' -> "ㅊ"
        in '카'..'킿' -> "ㅋ"
        in '타'..'팋' -> "ㅌ"
        in '파'..'핗' -> "ㅍ"
        in '하'..'힣' -> "ㅎ"
        else -> "#"
    }
}