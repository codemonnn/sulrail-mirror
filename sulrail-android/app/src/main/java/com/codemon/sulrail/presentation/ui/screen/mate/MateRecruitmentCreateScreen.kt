package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar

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
                title = "모집 글을 작성하세요",
                onNavigationClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // 제목 입력
            TitleSection(
                title = uiState.mateRecruitment.title,
                onTitleChange = viewModel::updateTitle
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 여행 스타일 선택
            TravelStyleSection(
                selectedStyle = uiState.mateRecruitment.style,
                onStyleSelected = viewModel::selectTravelStyle
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 예산 경비 입력
            BudgetSection(
                budget = uiState.budgetText,
                onBudgetChange = viewModel::updateBudget
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 모집 성별 선택
            GenderFilterSection(
                selectedGender = uiState.mateRecruitment.genderFilter,
                onGenderSelected = viewModel::selectGenderFilter
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 연령대 선택
            AgeRangeSection(
                minAge = uiState.mateRecruitment.minimumAgeFilter?.toInt() ?: 20,
                maxAge = uiState.mateRecruitment.maximumAgeFilter?.toInt() ?: 35,
                onAgeRangeChanged = viewModel::updateAgeRange
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 상세 설명 입력
            ContentSection(
                content = uiState.mateRecruitment.content,
                onContentChange = viewModel::updateContent
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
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
            
            // 버튼 영역
            ButtonSection(
                isLoading = uiState.isLoading,
                onTemporarySave = { /* TODO: 임시저장 기능 */ },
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
    Column {
        Text(
            text = "제목",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                placeholder = {
                    Text(
                        text = "구미 - 광양 - 청도 렛츠고",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            
            // 코스 보기 버튼 (현재는 비활성화)
            OutlinedButton(
                onClick = { /* TODO: 코스 보기 기능 */ },
                modifier = Modifier.size(width = 80.dp, height = 56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📍",
                        fontSize = 16.sp
                    )
                    Text(
                        text = "코스 보기",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
    Column {
        Text(
            text = "여행 스타일",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        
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

@Composable
fun BudgetSection(
    budget: String,
    onBudgetChange: (String) -> Unit
) {
    Column {
        Text(
            text = "예상 경비",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        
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
                modifier = Modifier.width(120.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Text(
                text = "원 이하",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GenderFilterSection(
    selectedGender: GenderFilter,
    onGenderSelected: (GenderFilter) -> Unit
) {
    Column {
        Text(
            text = "모집 성별",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterButton(
                text = "남성",
                isSelected = selectedGender == GenderFilter.MALE,
                onClick = { onGenderSelected(GenderFilter.MALE) },
                modifier = Modifier.weight(1f)
            )
            FilterButton(
                text = "여성",
                isSelected = selectedGender == GenderFilter.FEMALE,
                onClick = { onGenderSelected(GenderFilter.FEMALE) },
                modifier = Modifier.weight(1f)
            )
            FilterButton(
                text = "상관 없음",
                isSelected = selectedGender == GenderFilter.ALL,
                onClick = { onGenderSelected(GenderFilter.ALL) },
                modifier = Modifier.weight(1f)
            )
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
    
    // 외부에서 변경된 minAge, maxAge를 슬라이더 상태에 반영
    LaunchedEffect(minAge, maxAge) {
        sliderRange = minAge.toFloat()..maxAge.toFloat()
    }
    
    Column {
        Text(
            text = "연령대",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            RangeSlider(
                value = sliderRange,
                onValueChange = { range ->
                    sliderRange = range
                    onAgeRangeChanged(range.start.toInt(), range.endInclusive.toInt())
                },
                valueRange = 20f..60f,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )
            
            // 연령 표시 라벨
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "20",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // 선택된 연령 표시
                Row(
                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = minAge.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = maxAge.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Text(
                    text = "60+",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
    Column {
        Text(
            text = "상세 설명",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            placeholder = {
                Text(
                    text = "동행 게시글 내용을 작성해 주세요.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = RoundedCornerShape(12.dp),
            maxLines = 5
        )
    }
}

@Composable
fun ButtonSection(
    isLoading: Boolean,
    onTemporarySave: () -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onSubmit,
            modifier = Modifier.weight(1f).height(56.dp),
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