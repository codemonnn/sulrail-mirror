package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CustomDatePickerModal
import com.codemon.sulrail.presentation.ui.component.RegionBoxWithBottomSheet
import java.time.format.DateTimeFormatter

/**
 * 동행 필터 사이드 드로어
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MateFilterDrawer(
    viewModel: MateViewModel,
    onCloseDrawer: () -> Unit
) {
    val filterState by viewModel.filterState.collectAsState()
    
    // 에러 메시지 표시
    LaunchedEffect(filterState.errorMessage) {
        filterState.errorMessage?.let {
            // 에러 처리 (예: SnackBar)
            viewModel.clearFilterError()
        }
    }
    
    // DatePicker Modal
    if (filterState.isDatePickerVisible) {
        CustomDatePickerModal(
            isVisible = true,
            onDismiss = { viewModel.hideDatePicker() },
            onDateRangeSelected = { dateRange ->
                // 날짜 선택 시 상태는 업데이트하지만 모달은 닫지 않음
                // 확인 버튼을 눌렀을 때만 onDismiss()가 호출되어 모달이 닫힘
                viewModel.selectDateRange(dateRange)
            },
            selectedDateRange = filterState.dateRange
        )
    }
    
    Surface(
        modifier = Modifier
            .width(320.dp)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 헤더
            Text(
                text = "필터",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 여행 기간
            FilterSection(title = "여행 기간") {
                FilterChip(
                    text = if (filterState.dateRange.startDate != null && filterState.dateRange.endDate != null) {
                        "${filterState.dateRange.startDate?.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))} ~ ${filterState.dateRange.endDate?.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))}"
                    } else {
                        "날짜 선택"
                    },
                    isSelected = filterState.dateRange.startDate != null,
                    onClick = { viewModel.showDatePicker() }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 여행 지역
            FilterSection(title = "여행 지역") {
                if (filterState.isLoadingRegions) {
                    Text(
                        text = "지역 정보를 불러오는 중...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    // 선택된 지역들 표시
                    if (filterState.selectedRegionNames.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            filterState.selectedRegionNames.forEachIndexed { index, region ->
                                SelectedRegionChip(
                                    text = region,
                                    onRemove = { viewModel.removeSelectedRegion(index) }
                                )
                            }
                        }
                    }
                    
                    // 지역 선택 박스 (BottomSheet 방식)
                    RegionBoxWithBottomSheet(
                        selectedRegions = filterState.selectedRegionNames,
                        region = filterState.regions,
                        onRegionSelected = { regionCode, regionName ->
                            viewModel.addSelectedRegion(regionCode, regionName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 예상 경비
            FilterSection(title = "예상 경비") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BudgetTextField(
                        value = filterState.minBudget,
                        onValueChange = viewModel::updateMinBudget,
                        placeholder = "최소",
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "~")
                    BudgetTextField(
                        value = filterState.maxBudget,
                        onValueChange = viewModel::updateMaxBudget,
                        placeholder = "최대",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 여행 스타일
            FilterSection(title = "여행 스타일 (선택)") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TravelStyle.values().forEach { style ->
                        FilterChip(
                            text = when(style) {
                                TravelStyle.RELAXED -> "휴식"
                                TravelStyle.ACTIVE -> "활동"
                                TravelStyle.CULTURAL -> "문화"
                                TravelStyle.FOODIE -> "맛집"
                            },
                            isSelected = filterState.selectedTravelStyles.contains(style),
                            onClick = { viewModel.toggleTravelStyle(style) }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 성별
            FilterSection(title = "성별 (선택)") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GenderFilter.values().forEach { gender ->
                        FilterChip(
                            text = when(gender) {
                                GenderFilter.MALE -> "남성만"
                                GenderFilter.FEMALE -> "여성만"
                                GenderFilter.ANY -> "혼성"
                            },
                            isSelected = filterState.selectedGenders.contains(gender),
                            onClick = { viewModel.toggleGender(gender) }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 연령대
            FilterSection(title = "연령대") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AgeTextField(
                        value = filterState.minAge,
                        onValueChange = viewModel::updateMinAge,
                        placeholder = "최소 나이",
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "~")
                    AgeTextField(
                        value = filterState.maxAge,
                        onValueChange = viewModel::updateMaxAge,
                        placeholder = "최대 나이", 
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 버튼들
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.clearFilter() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "초기화",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Button(
                    onClick = {
                        viewModel.applyFilter()
                        onCloseDrawer()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "적용",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * 필터 섹션 타이틀과 컨텐츠
 */
@Composable
fun FilterSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

/**
 * 필터 칩 (선택 가능한 버튼)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                }
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) {
                Color.White
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

/**
 * X 버튼이 있는 선택된 지역 칩
 */
@Composable
fun SelectedRegionChip(
    text: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "제거",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}


/**
 * 예산 입력 필드
 */
@Composable
fun BudgetTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            // 숫자만 입력 가능하도록 필터링
            if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                onValueChange(newValue)
            }
        },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        suffix = { Text("원", style = MaterialTheme.typography.bodyMedium) },
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(8.dp),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

/**
 * 나이 입력 필드
 */
@Composable
fun AgeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            // 숫자만 입력 가능하고 1~100 범위로 제한
            if (newValue.isEmpty() || (newValue.all { it.isDigit() } && newValue.toIntOrNull()?.let { it in 1..100 } == true)) {
                onValueChange(newValue)
            }
        },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        suffix = { Text("세", style = MaterialTheme.typography.bodyMedium) },
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(8.dp),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

@Preview(showBackground = true)
@Composable
fun MateFilterDrawerPreview() {
    SulrailTheme {
        MateFilterDrawer(
            viewModel = hiltViewModel(),
            onCloseDrawer = {}
        )
    }
}