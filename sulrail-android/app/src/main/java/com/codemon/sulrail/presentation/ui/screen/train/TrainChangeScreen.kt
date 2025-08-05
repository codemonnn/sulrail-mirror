package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.DatePickerModal

@Composable
fun TrainChangeScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToTrainPick: () -> Unit = {},
    viewModel: TrainChangeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0].language

    val stationList = listOf(
        Station("가남역", "Ganam"), Station("나전역", "Najun"), Station("다시역", "Dasi"),
        Station("마산역", "Masan"), Station("반성역", "Banseong"), Station("사릉역", "Sareung"),
        Station("아산역", "Asan"), Station("장사역", "Jangsa"), Station("창원역", "Changwon"),
        Station("태백역", "Taebaek"), Station("판교(경기)역", "Pangyo"), Station("하동역", "Hadong"),
        Station("가평역", "Gapyeong"), Station("나주역", "Naju"), Station("단양역", "Danyang"),
        Station("마석역", "Maseok"), Station("백양리역", "Baegyang-ri"), Station("사북역", "Sabuk"),
        Station("아우라지역", "Aurae"), Station("장성역", "Jangseong"), Station("창원중앙역", "Changwonjungang"),
        Station("태화강역", "Taehwagang"), Station("판교(충남)역", "Pangyo (Chungnam)"), Station("하양역", "Hayang")
    )

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "탑승 열차 변경",
                onNavigationClick = onNavigateBack
            )
        },
        bottomBar = {
            Button(
                onClick = onNavigateToTrainPick,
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
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
                    .background(Color(0xFFF8F9FA), RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .padding(vertical = 20.dp)
            ) {
                Text(
                    text = "출발역 ➜ 도착역",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    val departureStationList = stationList
                        .filter { it != uiState.arrival }
                        .sortedBy { it.nameKo } // 한글만 기준
//                        언어 분기
//                        .let {
//                            if (locale == "ko") {
//                                it.sortedBy { station -> station.nameKo }
//                            } else {
//                                it.sortedBy { station -> station.nameEn }
//                            }
//                        }
                    LocationBoxWithBottomSheet(
                        selectedStation = uiState.departure,
                        stationList = departureStationList,
                        onStationSelected = { viewModel.setDeparture(it) },
                        modifier = Modifier.weight(1f),
                        locale = locale
                    )

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF96D1DA))
                            .clickable { viewModel.swapStations() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⇄", color = Color.White, fontSize = 16.sp)
                    }
                    val arrivalStationList = stationList
                        .filter { it != uiState.departure }
                        .sortedBy { it.nameKo } // 한글만 기준
//                        언어 분기
//                        .let {
//                            if (locale == "ko") {
//                                it.sortedBy { station -> station.nameKo }
//                            } else {
//                                it.sortedBy { station -> station.nameEn }
//                            }
//                        }
                    LocationBoxWithBottomSheet(
                        selectedStation = uiState.arrival,
                        stationList = arrivalStationList,
                        onStationSelected = { viewModel.setArrival(it) },
                        modifier = Modifier.weight(1f),
                        locale = locale
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("날짜 선택", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = uiState.formattedDateTime,
                        color = Color.Black,
                    )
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

            Spacer(modifier = Modifier.height(24.dp))
            Text("승객 정보", fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column {
                    PassengerSelector("어른", uiState.adultCount) { viewModel.setPassengerCount("어른", it) }
                    PassengerSelector("어린이", uiState.childCount) { viewModel.setPassengerCount("어린이", it) }
                    PassengerSelector("경로", uiState.seniorCount) { viewModel.setPassengerCount("경로", it) }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}



/**
 * 승객 정보 입력
 */
@Composable
fun PassengerSelector(label: String, count: Int, onCountChanged: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(label)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { if (count > 0) onCountChanged(count - 1) }) { Text("-") }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$count",
                modifier = Modifier.width(24.dp), // 고정 너비 지정
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { onCountChanged(count + 1) }) { Text("+") }
        }
    }
}

/**
 * 기차역 선택 박스
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LocationBoxWithBottomSheet(
    selectedStation: Station?,
    stationList: List<Station>,
    onStationSelected: (Station) -> Unit,
    modifier: Modifier = Modifier,
    locale: String // 언어 분기
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }

    val groupedStations = stationList // 한글만 기준
        .sortedBy { it.nameKo }
        .groupBy { initialConsonant(it.nameKo) }
//    언어 분기
//    val groupedStations = if (locale == "ko") {
//        stationList
//            .sortedBy { it.nameKo }
//            .groupBy { initialConsonant(it.nameKo) }
//    } else {
//        stationList
//            .sortedBy { it.nameEn }
//            .groupBy { it.nameEn.first().uppercaseChar() }
//    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = bottomSheetState
        ) {
            LazyColumn(
                modifier = Modifier.heightIn(max = 550.dp)
            ) {
                groupedStations.forEach { (consonant, stations) ->
                    stickyHeader {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.LightGray)
                                .padding(8.dp)
                        ) {
                            Text(text = consonant.toString(), fontWeight = FontWeight.Bold)
                        }
                    }
                    items(stations) { station ->
                        ListItem(
                            headlineContent = {
                                Text(station.nameKo) // 한글만 기준
//                                언어 분기
//                                Text(if (locale == "ko") station.nameKo else station.nameEn)
                            },
                            modifier = Modifier
                                .clickable {
                                    onStationSelected(station)
                                    showSheet = false
                                }
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
            .clickable { showSheet = true },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = selectedStation?.nameKo ?: "선택",  // 한글만 기준
//                언어 분기
//                text = when {
//                    selectedStation == null -> "선택"
//                    locale == "ko" -> selectedStation.nameKo
//                    else -> selectedStation.nameEn
//                },
                fontWeight = FontWeight.Bold,
                color = if (selectedStation == null) Color.Gray else Color.Black
            )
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
        else -> "#" }
}

