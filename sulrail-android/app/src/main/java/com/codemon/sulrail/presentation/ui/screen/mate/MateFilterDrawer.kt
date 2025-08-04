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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.presentation.theme.SulrailTheme

/**
 * 동행 필터 사이드 드로어
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MateFilterDrawer(
    onCloseDrawer: () -> Unit
) {
    var selectedPeriod by remember { mutableStateOf("2025.08.17 ~ 2025.08.18") }
    var selectedRegions by remember { mutableStateOf(setOf("서울 동작구", "경남 진주시")) }
    var selectedCity by remember { mutableStateOf("시/도") }
    var selectedDistrict by remember { mutableStateOf("시/군/구") }
    var minBudget by remember { mutableStateOf("000,000") }
    var maxBudget by remember { mutableStateOf("000,000") }
    var selectedTravelStyle by remember { mutableStateOf(setOf("빽빽빽빽")) }
    var selectedGender by remember { mutableStateOf(setOf("남성")) }
    var selectedAgeGroups by remember { mutableStateOf(setOf("20세 ~ 30세")) }
    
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
                    text = selectedPeriod,
                    isSelected = true,
                    onClick = { /* TODO: 날짜 선택 */ }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 여행 지역
            FilterSection(title = "여행 지역") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedRegions.forEach { region ->
                        FilterChip(
                            text = region,
                            isSelected = true,
                            onClick = { 
                                selectedRegions = selectedRegions - region
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DropdownChip(
                        text = selectedCity,
                        modifier = Modifier.weight(1f),
                        onClick = { /* TODO: 시/도 선택 */ }
                    )
                    DropdownChip(
                        text = selectedDistrict,
                        modifier = Modifier.weight(1f),
                        onClick = { /* TODO: 시/군/구 선택 */ }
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
                        value = minBudget,
                        onValueChange = { minBudget = it },
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "~")
                    BudgetTextField(
                        value = maxBudget,
                        onValueChange = { maxBudget = it },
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
                    val travelStyles = listOf("빽빽빽빽", "느긋느긋")
                    travelStyles.forEach { style ->
                        FilterChip(
                            text = style,
                            isSelected = selectedTravelStyle.contains(style),
                            onClick = {
                                selectedTravelStyle = if (selectedTravelStyle.contains(style)) {
                                    selectedTravelStyle - style
                                } else {
                                    selectedTravelStyle + style
                                }
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 모집 성별
            FilterSection(title = "성별 (선택)") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val genders = listOf("남성", "여성")
                    genders.forEach { gender ->
                        FilterChip(
                            text = gender,
                            isSelected = selectedGender.contains(gender),
                            onClick = {
                                selectedGender = if (selectedGender.contains(gender)) {
                                    selectedGender - gender
                                } else {
                                    selectedGender + gender
                                }
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 연령대
            FilterSection(title = "연령대") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val ageGroups = listOf(
                        "10세 ~ 20세", "20세 ~ 30세", "30세 ~ 40세", 
                        "40세 ~ 50세", "50세 ~ 60세", "60세 이상"
                    )
                    ageGroups.forEach { ageGroup ->
                        FilterChip(
                            text = ageGroup,
                            isSelected = selectedAgeGroups.contains(ageGroup),
                            onClick = {
                                selectedAgeGroups = if (selectedAgeGroups.contains(ageGroup)) {
                                    selectedAgeGroups - ageGroup
                                } else {
                                    selectedAgeGroups + ageGroup
                                }
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 적용 버튼
            Button(
                onClick = {
                    // TODO: 필터 적용 로직
                    onCloseDrawer()
                },
                modifier = Modifier.fillMaxWidth(),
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
 * 드롭다운 칩 (▼ 표시가 있는 버튼)
 */
@Composable
fun DropdownChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "▼",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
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
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        suffix = { Text("원") },
        modifier = modifier,
        shape = RoundedCornerShape(8.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun MateFilterDrawerPreview() {
    SulrailTheme {
        MateFilterDrawer(
            onCloseDrawer = {}
        )
    }
}