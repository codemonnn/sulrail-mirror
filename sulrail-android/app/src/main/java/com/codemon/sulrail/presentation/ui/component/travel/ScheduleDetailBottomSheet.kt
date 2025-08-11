package com.codemon.sulrail.presentation.ui.component.travel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme

/**
 * 장소 상세 정보를 보여주는 Bottom Sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailBottomSheet(
    placeName: String,
    placeCategory: String,
    placeAddress: String,
    visitTime: String? = null,
    description: String? = null,
    planId: String? = null,
    onDismiss: () -> Unit,
    onLocationClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onTimeUpdate: ((String, String?) -> Unit)? = null
) {
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    // 편집 상태 관리
    var isEditing by remember { mutableStateOf(false) }
    var editingHour by remember { mutableStateOf("") }
    var editingMinute by remember { mutableStateOf("") }
    
    // 초기화 시에만 visitTime 분리 (편집 모드가 아닐 때만)
    LaunchedEffect(visitTime, isEditing) {
        if (!isEditing && visitTime != null && visitTime.contains(":")) {
            val parts = visitTime.split(":")
            if (parts.size >= 2) {
                editingHour = parts[0]
                editingMinute = parts[1]
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = bottomSheetState,
        dragHandle = {
            // 커스텀 드래그 핸들
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        RoundedCornerShape(2.dp)
                    )
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            // 헤더 - 장소명과 우측 화살표
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLocationClick() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = placeName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = placeCategory,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    if (placeAddress.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = placeAddress,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right_fill),
                    contentDescription = "상세보기",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onLocationClick() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = "시간",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                if (isEditing) {
                    // 편집 모드: 시간/분 별도 입력 필드
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "시작 시간 : ",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                        
                        // 시간 입력 - 커스텀 패딩을 위한 BasicTextField
                        Box(
                            modifier = Modifier
                                .width(45.dp)
                                .height(36.dp)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicTextField(
                                value = editingHour,
                                onValueChange = { newValue: String ->
                                    if (newValue.length <= 2 && newValue.all { it.isDigit() }) {
                                        editingHour = newValue
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (editingHour.isEmpty()) {
                                            Text(
                                                "HH",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center
                                                )
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                        
                        Text(
                            text = ":",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        
                        // 분 입력 - 커스텀 패딩을 위한 BasicTextField
                        Box(
                            modifier = Modifier
                                .width(45.dp)
                                .height(36.dp)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicTextField(
                                value = editingMinute,
                                onValueChange = { newValue ->
                                    if (newValue.length <= 2 && newValue.all { it.isDigit() }) {
                                        editingMinute = newValue
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (editingMinute.isEmpty()) {
                                            Text(
                                                "MM",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center
                                                )
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                } else {
                    // 표시 모드: 텍스트
                    Text(
                        text = if (visitTime != null) "시작 시간 : $visitTime" else "시작 시간 : 설정되지 않음",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (visitTime != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 설명 (있는 경우)
            description?.let { desc ->
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 하단 액션 버튼들
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isEditing) {
                    // 편집 모드: 취소/확인 버튼
                    OutlinedButton(
                        onClick = {
                            // 취소: 필드를 비우고 편집 모드 종료
                            editingHour = ""
                            editingMinute = ""
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(
                            text = "취소",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            // 확인: API 호출
                            planId?.let { id ->
                                val timeToUpdate = if (editingHour.isBlank() || editingMinute.isBlank()) {
                                    null
                                } else {
                                    "$editingHour:$editingMinute"
                                }
                                onTimeUpdate?.invoke(id, timeToUpdate)
                            }
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "확인",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                } else {
                    // 표시 모드: 삭제하기/수정하기 버튼
                    OutlinedButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)
                        )
                    ) {
                        Text(
                            text = "삭제하기",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            // 편집 모드로 전환 - placeholder가 보이도록 필드를 비움
                            editingHour = ""
                            editingMinute = ""
                            isEditing = true
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "수정하기",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

/**
 * 기차 상세 정보를 보여주는 Bottom Sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainDetailBottomSheet(
    trainName: String,
    departureStation: String,
    arrivalStation: String,
    departureTime: String,
    arrivalTime: String,
    duration: String,
    trainType: String,
    onDismiss: () -> Unit,
    onChangeTrainClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = bottomSheetState,
        dragHandle = {
            // 커스텀 드래그 핸들
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        RoundedCornerShape(2.dp)
                    )
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            // 헤더 - 기차 정보
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trainName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // 기차 타입 태그
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = trainType,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 출발지 → 도착지 정보
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 출발 정보
                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "출발시간 :",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = departureTime,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = departureStation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                // 기차 레일 시각화
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )

                        Icon(
                            painter = painterResource(id = R.drawable.ic_train_fill),
                            contentDescription = "기차",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )

                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = duration,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                // 도착 정보
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "도착시간 :",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = arrivalTime,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = arrivalStation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Spacer(modifier = Modifier.height(20.dp))

            // 하단 액션 버튼들
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 삭제하기 버튼
                OutlinedButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)
                    )
                ) {
                    Text(
                        text = "삭제하기",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                }

                // 기차 변경하기 버튼
                Button(
                    onClick = onChangeTrainClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "기차 변경하기",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

/**
 * Bottom Sheet들을 미리보기로 표시하는 컴포저블
 */
@Composable
fun ScheduleDetailBottomSheetPreview() {
    var showPlaceSheet by remember { mutableStateOf(false) }
    var showTrainSheet by remember { mutableStateOf(false) }

    SulrailTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { showPlaceSheet = true }
            ) {
                Text("장소 상세 Bottom Sheet 보기")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { showTrainSheet = true }
            ) {
                Text("기차 상세 Bottom Sheet 보기")
            }
        }

        // 장소 상세 Bottom Sheet
        if (showPlaceSheet) {
            PlaceDetailBottomSheet(
                placeName = "금송떡미",
                placeCategory = "카페/디저트",
                placeAddress = "부산 해운대구",
                visitTime = "13:00",
                description = "아메리카노의 스모키 맛있는 금송떡미 부산 해운대구에 위치한 오션뷰로 힐링 보이는 예쁜 감성 카페입니다.",
                onDismiss = { showPlaceSheet = false },
                onLocationClick = {
                    showPlaceSheet = false
                    // 장소 상세 페이지로 이동
                },
                onDeleteClick = {
                    showPlaceSheet = false
                    // 삭제 로직
                }
            )
        }

        // 기차 상세 Bottom Sheet
        if (showTrainSheet) {
            TrainDetailBottomSheet(
                trainName = "서울-부산",
                departureStation = "서울역",
                arrivalStation = "부산역",
                departureTime = "19:54",
                arrivalTime = "21:40",
                duration = "1시간46분",
                trainType = "직통",
                onDismiss = { showTrainSheet = false },
                onChangeTrainClick = {
                    showTrainSheet = false
                    // 기차 변경 화면으로 이동
                },
                onDeleteClick = {
                    showTrainSheet = false
                    // 삭제 로직
                }
            )
        }
    }
}