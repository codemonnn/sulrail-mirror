package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.SectionTitle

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

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "동행 모집 글 작성",
                onNavigationClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 제목 입력
            TitleSection(
                title = uiState.mateRecruitment.title,
                onTitleChange = viewModel::updateTitle
            )

            // 여행 스타일 선택
            TravelStyleSection(
                selectedStyle = uiState.mateRecruitment.style,
                onStyleSelected = viewModel::selectTravelStyle
            )

            // 예산 경비 입력
            BudgetSection(
                budget = uiState.budgetText,
                onBudgetChange = viewModel::updateBudget
            )

            // 모집 성별 선택
            GenderFilterSection(
                selectedGender = uiState.mateRecruitment.genderFilter,
                onGenderSelected = viewModel::selectGenderFilter
            )

            // 모집 인원 선택
            RecruitmentCountSection(
                selectedCount = uiState.selectedRecruitmentCount,
                onCountSelected = viewModel::selectRecruitmentCount
            )

            // 연령대 선택
            AgeRangeSection(
                minAge = uiState.mateRecruitment.minimumAgeFilter?.toInt() ?: 20,
                maxAge = uiState.mateRecruitment.maximumAgeFilter?.toInt() ?: 60,
                onAgeRangeChanged = viewModel::updateAgeRange
            )

            // 상세 설명 입력
            ContentSection(
                content = uiState.mateRecruitment.content,
                onContentChange = viewModel::updateContent
            )

            // 유효성 검증 오류 메시지
            uiState.validationError?.let { error ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 버튼 영역
            ButtonSection(
                isLoading = uiState.isLoading,
                onSubmit = viewModel::createMateRecruitment
            )
        }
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
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SectionTitle(title = "제목")

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    placeholder = {
                        Text(
                            text = "제목을 입력해주세요.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // 코스 보기 버튼
                Button(
                    onClick = { /* TODO: 코스 보기 기능 */ },
                    modifier = Modifier.size(width = 80.dp, height = 56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "코스\n선택",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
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
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SectionTitle(title = "여행 스타일")

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TravelStyle.entries.forEach { style ->
                    FilterButton(
                        text = style.displayName,
                        isSelected = selectedStyle == style,
                        onClick = { onStyleSelected(style) },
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SectionTitle(title = "예상 경비")

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = budget,
                    onValueChange = onBudgetChange,
                    placeholder = {
                        Text(
                            text = "000,000",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.width(150.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text(
                    text = "원 이하",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GenderFilterSection(
    selectedGender: GenderFilter,
    onGenderSelected: (GenderFilter) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SectionTitle(title = "모집 성별")

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                FilterButton(
                    text = "성별 무관",
                    isSelected = selectedGender == GenderFilter.ALL,
                    onClick = { onGenderSelected(GenderFilter.ALL) },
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
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SectionTitle(title = "모집 인원")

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
                    shape = RoundedCornerShape(12.dp)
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
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SectionTitle(title = "연령대")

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
                    text = if(minAge == 20 && maxAge == 60) "연령 무관" else "${minAge}세 이상 ${maxAge}세 이하",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "20",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "60+",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))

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
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )
            }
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
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SectionTitle(title = "상세 설명")

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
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
                maxLines = 6
            )
        }
    }
}

@Composable
fun ButtonSection(
    isLoading: Boolean,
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
                containerColor = MaterialTheme.colorScheme.primary
            ),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "모집하기",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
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
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                Color.Transparent
            }
        ),
        shape = RoundedCornerShape(24.dp),
        border = if (!isSelected) {
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline
            )
        } else null
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MateRecruitmentCreateScreenPreview() {
    SulrailTheme {
        MateRecruitmentCreateScreen(
            navController = rememberNavController()
        )
    }
}