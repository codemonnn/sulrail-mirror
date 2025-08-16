package com.codemon.sulrail.presentation.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.profile.MannerRating
import com.codemon.sulrail.domain.entity.profile.TravelReview
import com.codemon.sulrail.presentation.ui.component.Loading
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.presentation.ui.component.SulrailSpeedSection

@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun ProfileDetailScreen (
    navController: NavController,
    viewModel: ProfileDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // 헤더 영역
            item {
                TopBarSection(navController, uiState)
            }

            // 프로필 정보 카드
            item {
                Spacer(modifier = Modifier.height(16.dp))
                ProfileInfoCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    uiState = uiState,
                    onEditClick = { /* 프로필 수정 화면으로 이동 */ }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                SulrailSpeedSection(
                    sulrailSpeed = uiState.memberInfo.sulrailSpeed,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // 받은 매너 평가 섹션
            item {
                Spacer(modifier = Modifier.height(16.dp))
                MannerRatingSection(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    ratings = uiState.mannerRatings
                )
            }

            // 받은 후기 섹션
            item {
                Spacer(modifier = Modifier.height(16.dp))
                ReviewSection(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    reviews = uiState.receivedReviews
                )
            }
        }

        // 로딩 처리
        if (uiState.isLoading) {
            Loading(modifier = Modifier.fillMaxSize())
        }

        // 에러 처리
        uiState.errorMessage?.let { message ->
            ErrorMessage(
                errorMessage = message,
                onErrorCleared = { viewModel.clearError() }
            )
        }
    }
}


@Composable
private fun TopBarSection(navController: NavController, uistate: ProfileDetailUiState) {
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
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painterResource(id = R.drawable.ic_back_fill),
                    contentDescription = "뒤로가기",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            
            Text(
                text = "${uistate.memberInfo.nickname}님의 프로필",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
            
            // 빈 공간을 위한 Spacer (대칭성을 위해)
            Spacer(modifier = Modifier.width(48.dp))
        }
    }
}
@Composable
private fun ProfileInfoCard(
    modifier: Modifier = Modifier,
    uiState: ProfileDetailUiState,
    onEditClick: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // 프로필 이미지와 편집 버튼
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // 프로필 이미지와 정보
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 프로필 이미지
                    ProfileImage(
                        imageUrl = uiState.memberInfo.profile,
                        nickname = uiState.memberInfo.nickname,
                        size = 60.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = uiState.memberInfo.nickname,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // 스탬프 페이지 이동 버튼
                Button(
                    onClick = onEditClick,
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    IconButton(onClick = {}) {
                        Icon(
                            painterResource(id = R.drawable.ic_stamp_fill),
                            contentDescription = "스탬프 페이지 이동",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 기본 정보
            ProfileInfoRow("성별", uiState.memberInfo.gender)
            ProfileInfoRow("생일", uiState.memberInfo.birthDate)
            ProfileInfoRow("MBTI", uiState.memberInfo.mbti ?: "MBTI를 선택해주세요")

            Spacer(modifier = Modifier.height(16.dp))

            // 소개
            Text(
                text = "소개",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = uiState.memberInfo.introduction ?: "소개를 입력해주세요",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

        }
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MannerRatingSection(
    modifier: Modifier = Modifier,
    ratings: List<MannerRating>
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "받은 매너 평가",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (ratings.isEmpty()) {
                Text(
                    text = "아직 받은 매너 평가가 없습니다.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                ratings.forEach { rating ->
                    MannerRatingItem(rating = rating)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun MannerRatingItem(
    rating: MannerRating
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rating.emoji,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = rating.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = rating.count.toString(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ReviewSection(
    modifier: Modifier = Modifier,
    reviews: List<TravelReview>
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "받은 후기 ${reviews.size}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (reviews.isEmpty()) {
                Text(
                    text = "아직 받은 후기가 없습니다.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                reviews.forEach { review ->
                    ReviewItem(review = review)
                    if (review != reviews.last()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color.Gray.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewItem(
    review: TravelReview
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 별점 표시
            Text(
                text = "★".repeat(review.rating),
                fontSize = 14.sp,
                color = Color(0xFFFFD700) // 금색
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = review.content,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 20.sp
        )
    }
}


@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun ProfileImage(
    imageUrl: String?,
    nickname: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Gray),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrEmpty()) {
            GlideImage(
                model = imageUrl,
                contentDescription = "프로필 이미지",
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            ) {
                // 로딩 실패시 fallback
                it.error(R.drawable.ic_launcher_foreground) // 기본 이미지로 변경 가능
                    .placeholder(R.drawable.ic_launcher_foreground) // 로딩 중 표시할 이미지
            }
        } else {
            // 이미지 URL이 없을 때 닉네임 첫 글자 표시
            Text(
                text = nickname.firstOrNull()?.toString()?.uppercase() ?: "?",
                color = Color.White,
                fontSize = (size.value * 0.4f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
