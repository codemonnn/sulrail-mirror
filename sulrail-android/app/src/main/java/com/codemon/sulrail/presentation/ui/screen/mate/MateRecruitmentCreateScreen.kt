package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import androidx.compose.material3.OutlinedTextFieldDefaults
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateRecruitmentCreateScreen(
    navController: NavController,
    onCreateComplete: () -> Unit = {},
    viewModel: MateRecruitmentCreateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isCreateComplete) {
        if (uiState.isCreateComplete) {
            onCreateComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        MateRecruitmentCreateHeader(
            onNavigateBack = { navController.popBackStack() }
        )
        // 입력 폼 영역
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TitleSection(
                title = uiState.mateRecruitment.title,
                onTitleChange = viewModel::updateTitle
            )
            TravelStyleSection(
                selectedStyle = uiState.mateRecruitment.style,
                onStyleSelected = viewModel::selectTravelStyle
            )
            BudgetSection(
                budget = uiState.budgetText,
                onBudgetChange = viewModel::updateBudget
            )
            GenderFilterSection(
                selectedGender = uiState.mateRecruitment.genderFilter,
                onGenderSelected = viewModel::selectGenderFilter
            )
            RecruitmentCountSection(
                selectedCount = uiState.selectedRecruitmentCount,
                onCountSelected = viewModel::selectRecruitmentCount
            )
            AgeRangeSection(
                minAge = uiState.mateRecruitment.minimumAgeFilter?.toInt() ?: 20,
                maxAge = uiState.mateRecruitment.maximumAgeFilter?.toInt() ?: 60,
                onAgeRangeChanged = viewModel::updateAgeRange
            )
            ContentSection(
                content = uiState.mateRecruitment.content,
                onContentChange = viewModel::updateContent
            )
        }
        // 하단 버튼 영역
        ButtonSection(
            isLoading = uiState.isLoading,
            isFormValid = isFormValid(uiState),
            onSubmit = viewModel::createMateRecruitment
        )
    }
}

@Composable
fun TitleSection(
    title: String,
    onTitleChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "동행 모집글의 제목을 입력해 주세요",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 30) onTitleChange(it) },
                placeholder = { Text(text = "어떤 동행을 찾고 계신가요?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${title.length}/30",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (title.length > 30) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TravelStyleSection(
    selectedStyle: TravelStyle?,
    onStyleSelected: (TravelStyle) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "여행의 분위기를 선택해 주세요",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterButton(
                        text = TravelStyle.RELAXED.displayName,
                        isSelected = selectedStyle == TravelStyle.RELAXED,
                        onClick = { onStyleSelected(TravelStyle.RELAXED) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterButton(
                        text = TravelStyle.ACTIVE.displayName,
                        isSelected = selectedStyle == TravelStyle.ACTIVE,
                        onClick = { onStyleSelected(TravelStyle.ACTIVE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterButton(
                        text = TravelStyle.CULTURAL.displayName,
                        isSelected = selectedStyle == TravelStyle.CULTURAL,
                        onClick = { onStyleSelected(TravelStyle.CULTURAL) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterButton(
                        text = TravelStyle.FOODIE.displayName,
                        isSelected = selectedStyle == TravelStyle.FOODIE,
                        onClick = { onStyleSelected(TravelStyle.FOODIE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun BudgetSection(
    budget: String,
    onBudgetChange: (String) -> Unit
) {
    val formatter = DecimalFormat("#,###")
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "예상되는 1인당 경비를 입력해 주세요",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = budget,
                    onValueChange = { input ->
                        val digitsOnly = input.replace("[^\\d]".toRegex(), "")
                        if (digitsOnly.isNotEmpty()) {
                            try {
                                val number = digitsOnly.toLong()
                                val limitedNumber = if (number > 1000000) 1000000 else number // 100만원 초과 시 100만원으로 설정
                                val formattedText = formatter.format(limitedNumber)
                                onBudgetChange(formattedText)
                            } catch (e: NumberFormatException) {
                                // 숫자가 너무 클 경우 100만원으로 설정
                                onBudgetChange("1,000,000")
                            }
                        } else {
                            onBudgetChange("")
                        }
                    },
                    placeholder = {
                        Text(
                            text = "경비를 입력해주세요",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.width(200.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "원 이하",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun GenderFilterSection(
    selectedGender: GenderFilter?,
    onGenderSelected: (GenderFilter) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "모집할 동행의 성별을 선택해 주세요",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterButton(
                    text = "혼성",
                    isSelected = selectedGender == GenderFilter.ANY,
                    onClick = { onGenderSelected(GenderFilter.ANY) },
                    modifier = Modifier.weight(1f)
                )
                FilterButton(
                    text = "남성만",
                    isSelected = selectedGender == GenderFilter.MALE,
                    onClick = { onGenderSelected(GenderFilter.MALE) },
                    modifier = Modifier.weight(1f)
                )
                FilterButton(
                    text = "여성만",
                    isSelected = selectedGender == GenderFilter.FEMALE,
                    onClick = { onGenderSelected(GenderFilter.FEMALE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecruitmentCountSection(
    selectedCount: Int?,
    onCountSelected: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "최대 모집 인원을 선택해 주세요",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedCount?.let { "${it}명" } ?: "인원 무관",
                    onValueChange = { },
                    readOnly = true,
                    placeholder = {
                        Text(
                            text = "모집 인원을 선택하세요",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "인원 무관",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        onClick = {
                            onCountSelected(null)
                            expanded = false
                        }
                    )
                    (2..10).forEach { count ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${count}명",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            onClick = {
                                onCountSelected(count)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeRangeSection(
    minAge: Int,
    maxAge: Int,
    onAgeRangeChanged: (Int, Int) -> Unit
) {
    var sliderRange by remember { mutableStateOf(minAge.toFloat()..maxAge.toFloat()) }
    LaunchedEffect(minAge, maxAge) {
        sliderRange = minAge.toFloat()..maxAge.toFloat()
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "모집할 동행의 연령대를 선택해 주세요",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "슬라이드를 움직여주세요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if(minAge == 20 && maxAge == 60) "연령 무관" else "${minAge}세 ~ ${if (maxAge == 60) "60세+" else "${maxAge}세"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            RangeSlider(
                value = sliderRange,
                onValueChange = { range ->
                    sliderRange = range
                    onAgeRangeChanged(range.start.toInt(), range.endInclusive.toInt())
                },
                valueRange = 20f..60f,
                steps = 0,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
fun ContentSection(
    content: String,
    onContentChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "여행 내용을 작성해 주세요",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { if (it.length <= 250) onContentChange(it) },
                placeholder = {
                    Text(
                        text = "동행인들이 알 수 있게 여행 내용을 작성해 주세요.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${content.length}/250",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (content.length > 250) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ButtonSection(
    isLoading: Boolean,
    isFormValid: Boolean,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onSubmit,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFormValid && !isLoading) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                }
            ),
            enabled = !isLoading && isFormValid
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "동행 모집하기",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isFormValid && !isLoading) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FilterButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                Color(0xFFF5F5F5)
            },
            contentColor = if (isSelected) {
                Color.White
            } else {
                Color(0xFF757575)
            }
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Black,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun MateRecruitmentCreateHeader(
    onNavigateBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        Color(0xFFB2CCFF)
                    )
                ),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        painter = painterResource(id = com.codemon.sulrail.R.drawable.ic_arrow_left_fill),
                        contentDescription = "뒤로가기",
                    )
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "동행 모집 글 작성",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "여행 동행을 모집할 정보를 입력해 주세요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
        }
    }
}

fun isFormValid(uiState: MateRecruitmentCreateUiState): Boolean {
    return uiState.mateRecruitment.title.isNotBlank() &&
            uiState.mateRecruitment.style != null &&
            uiState.mateRecruitment.genderFilter != null &&
            uiState.budgetText.isNotBlank() &&
            uiState.mateRecruitment.content.isNotBlank()
}