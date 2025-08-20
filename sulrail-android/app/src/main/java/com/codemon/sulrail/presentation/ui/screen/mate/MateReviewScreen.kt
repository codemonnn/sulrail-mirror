package com.codemon.sulrail.presentation.ui.screen.mate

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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateReviewScreen(
    navController: NavController,
    onReviewComplete: () -> Unit = {},
    viewModel: MateReviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isReviewComplete) {
        if (uiState.isReviewComplete) {
            onReviewComplete()
        }
    }

    MateReviewContent(
        uiState = uiState,
        onNavigationClick = { navController.popBackStack() },
        onFeelingSelected = viewModel::selectFeeling,
        onReviewTextChanged = viewModel::updateReviewText,
        onPreviousClick = viewModel::moveToPreviousTeammate,
        onNextClick = { viewModel.moveToNextTeammate() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateReviewContent(
    uiState: MateReviewUiState,
    onNavigationClick: () -> Unit = {},
    onFeelingSelected: (ReviewFeeling) -> Unit = {},
    onReviewTextChanged: (String) -> Unit = {},
    onPreviousClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "동행인에게 마음을 남겨주세요",
                onNavigationClick = onNavigationClick
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = 12.dp)
        ) {
            uiState.currentTeammate?.let { teammate ->
                // 동행인 프로필 영역
                ProfileSection(
                    teammate = teammate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                )

                // 리뷰 작성 영역
                ReviewSection(
                    teammate = teammate,
                    selectedFeeling = uiState.selectedFeeling,
                    reviewText = uiState.reviewText,
                    onFeelingSelected = onFeelingSelected,
                    onReviewTextChanged = onReviewTextChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                )

                // 유효성 검증 오류 메시지
                uiState.validationError?.let { error ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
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
                }

                // 하단 네비게이션 바
                NavigationBar(
                    currentProgress = uiState.currentProgress,
                    hasPreviousTeammate = uiState.hasPreviousTeammate,
                    isLastTeammate = uiState.isLastTeammate,
                    onPreviousClick = onPreviousClick,
                    onNextClick = onNextClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ProfileSection(
    teammate: BasicMember,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 32.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 프로필 이미지
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            GlideImage(
                model = teammate.profile,
                contentDescription = "장소 이미지",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                loading = placeholder(R.drawable.logo),
                failure = placeholder(R.drawable.logo)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 닉네임
        Text(
            text = teammate.nickname,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun ReviewSection(
    teammate: BasicMember,
    selectedFeeling: ReviewFeeling?,
    reviewText: String,
    onFeelingSelected: (ReviewFeeling) -> Unit,
    onReviewTextChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            text = "${teammate.nickname}님과의 동행은 어떠셨나요?",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 감정 선택 버튼
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ReviewFeeling.values().forEach { feeling ->
                FeelingButton(
                    feeling = feeling,
                    isSelected = selectedFeeling == feeling,
                    onClick = { onFeelingSelected(feeling) },
                    modifier = Modifier.weight(1f)
                )
                if (feeling != ReviewFeeling.values().last()) {
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // "후기 작성하기" 제목
        Text(
            text = "후기 작성하기",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 텍스트 입력 필드
        OutlinedTextField(
            value = reviewText,
            onValueChange = onReviewTextChanged,
            placeholder = {
                Text(
                    text = "동행인에 대한 구체적인 후기를 남겨주세요.",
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
fun FeelingButton(
    feeling: ReviewFeeling,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .height(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = feeling.emoji,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = feeling.displayName,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun NavigationBar(
    currentProgress: String,
    hasPreviousTeammate: Boolean,
    isLastTeammate: Boolean,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 좌측 영역 (이전 버튼 또는 빈 공간)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (hasPreviousTeammate) {
                Text(
                    text = "← 이전으로",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clickable { onPreviousClick() }
                        .padding(12.dp)
                )
            }
        }

        // 중앙 영역 (진행 상황)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = currentProgress,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }

        // 우측 영역 (다음 버튼)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = if (isLastTeammate) "완료" else "다음으로 →",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable { onNextClick() }
                    .padding(12.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MateReviewScreenPreview() {
    val sampleMates = listOf(
        BasicMember(
            id = 1L,
            profile = null,
            nickname = "이종현"
        ),
        BasicMember(
            id = 2L,
            profile = null,
            nickname = "서현호"
        ),
        BasicMember(
            id = 3L,
            profile = null,
            nickname = "백대환"
        )
    )

    val sampleUiState = MateReviewUiState(
        mateRecruitmentId = 1L,
        mates = sampleMates,
        currentMateIndex = 0,
        selectedFeeling = ReviewFeeling.GOOD,
        reviewText = "정말 즐거운 여행이었어요!",
        reviewDataMap = mapOf(
            1L to ReviewData(ReviewFeeling.GOOD, "정말 즐거운 여행이었어요!")
        ),
        isLoading = false,
        error = null,
        isReviewComplete = false,
        validationError = null
    )

    SulrailTheme {
        MateReviewContent(
            uiState = sampleUiState
        )
    }
}