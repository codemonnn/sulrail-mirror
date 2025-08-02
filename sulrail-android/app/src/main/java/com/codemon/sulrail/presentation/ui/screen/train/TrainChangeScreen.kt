import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import androidx.compose.foundation.lazy.items
import java.time.LocalDate

import com.codemon.sulrail.presentation.ui.component.DatePickerModal
import java.time.format.DateTimeFormatter


@Composable
fun TrainChangeScreen(
    onNavigateBack: () -> Unit = {}
) {

    val stationList = listOf(
        "가남역" to "Ganam",
        "나전역" to "Najun",
        "다시역" to "Dasi",
        "마산역" to "Masan",
        "반성역" to "Banseong",
        "사릉역" to "Sareung",
        "아산역" to "Asan",
        "장사역" to "Jangsa",
        "창원역" to "Changwon",
        "태백역" to "Taebaek",
        "판교(경기)역" to "Pangyo",
        "하동역" to "Hadong"
    )

    var departureKr by remember { mutableStateOf("") }
    val departureEn = stationList.find { it.first == departureKr }?.second ?: ""
    var arrivalKr by remember { mutableStateOf("") }
    val arrivalEn = stationList.find { it.first == arrivalKr }?.second ?: ""

    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedAmPm by remember { mutableStateOf<String?>(null) }
    var selectedHour by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = DateTimeFormatter.ofPattern("yy년 M월 d일 (E)")
    val displayText = if (selectedDate != null && selectedAmPm != null && selectedHour != null) {
        "${selectedDate!!.format(dateFormatter)} $selectedAmPm ${selectedHour}시"
    } else {
        "날짜 선택"
    }


    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "탑승 열차 변경",
                onNavigationClick = onNavigateBack
            )
        },
        bottomBar = {
            Button (
                onClick = {},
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
                    .border(
                        width = 1.dp,
                        color = Color(0xFFE0E0E0), // 연한 회색 테두리
                        shape = RoundedCornerShape(16.dp)
                    )
                    .background(
                        color = Color(0xFFF8F9FA), // 배경색 (이미지 기반 회색)
                        shape = RoundedCornerShape(16.dp)
                    )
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
                    LocationBoxWithBottomSheet(
                        selectedStationKr = departureKr,
                        selectedStationEn = departureEn,
                        stationList = stationList.filter { it.first != arrivalKr },
                        onStationSelected = { departureKr = it },
                        modifier = Modifier.weight(1f)
                    )

                    // 가운데 아이콘 원형 버튼
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF96D1DA))// 청록색
                            .clickable {
                                departureKr = arrivalKr.also { arrivalKr = departureKr }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⇄", color = Color.White, fontSize = 16.sp)
                    }

                    LocationBoxWithBottomSheet(
                        selectedStationKr = arrivalKr,
                        selectedStationEn = arrivalEn,
                        stationList = stationList.filter { it.first != departureKr },
                        onStationSelected = { arrivalKr = it },
                        modifier = Modifier.weight(1f)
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
                        text = displayText,
                        color = Color.White,
                    )
                }
            }
            if (showDatePicker) {
                DatePickerModal(
                    isVisible = true,
                    onDismiss = { showDatePicker = false },
                    onConfirm = { date, amPm, hour ->
                        selectedDate = date
                        selectedAmPm = amPm
                        selectedHour = hour
                        showDatePicker = false
                    },
                    selectedDate = selectedDate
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
                    PassengerSelector("어른")
                    PassengerSelector("어린이")
                    PassengerSelector("경로")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LocationBoxWithBottomSheet(
    selectedStationKr: String,
    selectedStationEn: String,
    stationList: List<Pair<String, String>>,
    onStationSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }

    // ㄱ~ㅎ 별로 묶기
    val groupedStations = stationList
        .sortedBy { it.first }
        .groupBy { initialConsonant(it.first) }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = bottomSheetState
        ) {
            LazyColumn (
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
                            Text(
                                text = consonant, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    items(stations) { station ->
                        ListItem(
                            headlineContent = { Text(station.first) },
                            modifier = Modifier
                                .clickable {
                                    onStationSelected(station.first)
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
                text = if (selectedStationKr.isBlank()) "선택" else selectedStationKr,
                fontWeight = FontWeight.Bold,
                color = if (selectedStationKr.isBlank()) Color.Gray else Color.Black
            )
            if (selectedStationKr.isNotBlank()) {
                Text(
                    text = selectedStationEn,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun PassengerSelector(label: String) {
    var count by remember { mutableStateOf(0) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Text(label)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { if (count > 0) count-- }) { Text("-") }
            Spacer(modifier = Modifier.width(8.dp))
            Text("$count")
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { count++ }) { Text("+") }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrainChangeScreenPreview() {
    MaterialTheme {
        TrainChangeScreen()
    }
}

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
