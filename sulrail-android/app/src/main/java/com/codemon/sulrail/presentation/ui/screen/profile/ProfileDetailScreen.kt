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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.profile.MannerRating
import com.codemon.sulrail.domain.entity.profile.TravelReview
import com.codemon.sulrail.domain.entity.member.MemberInfo
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.Loading
import com.codemon.sulrail.presentation.ui.component.ErrorMessage

// Main Screen
@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun ProfileDetailScreen (
    onBackClick: () -> Unit = {},
    viewModel: ProfileDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileDetailContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onEditClick = { /* 프로필 수정 화면으로 이동 */ },
        onErrorCleared = { viewModel.clearError() }
    )
}

// Content Composable for Preview Support
@Composable
fun ProfileDetailContent(
    uiState: ProfileDetailUiState,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onErrorCleared: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            // 헤더 영역
            item {
                ProfileDetailTopBar(
                    nickname = uiState.memberInfo.nickname,
                    onBackClick = onBackClick
                )
            }

            // 프로필 정보 카드 (동행 시속 포함)
            item {
                Spacer(modifier = Modifier.height(12.dp))
                ProfileDetailInfoCard(
                    memberInfo = uiState.memberInfo,
                    onEditClick = onEditClick,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            // 받은 매너 평가 섹션
            item {
                Spacer(modifier = Modifier.height(12.dp))
                ProfileDetailMannerRating(
                    ratings = uiState.mannerRatings,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            // 받은 후기 섹션
            item {
                Spacer(modifier = Modifier.height(12.dp))
                ProfileDetailReviewSection(
                    reviews = uiState.receivedReviews,
                    modifier = Modifier.padding(horizontal = 12.dp)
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
                onErrorCleared = onErrorCleared
            )
        }
    }
}

// Section Composables
@Composable
fun ProfileDetailTopBar(
    nickname: String,
    onBackClick: () -> Unit = {}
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
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    painterResource(id = R.drawable.ic_back_fill),
                    contentDescription = "뒤로가기",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            
            Text(
                text = "${nickname}님의 프로필",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
            
            // 빈 공간을 위한 Spacer (대칭성을 위해)
            Spacer(modifier = Modifier.width(48.dp))
        }
    }
}

@Composable
fun ProfileDetailInfoCard(
    memberInfo: MemberInfo,
    onEditClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                        imageUrl = memberInfo.profile,
                        nickname = memberInfo.nickname,
                        size = 60.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = memberInfo.nickname,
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
            ProfileInfoRow("성별", when(memberInfo.gender) {
                "MALE" -> "남성"
                "FEMALE" -> "여성"
                else -> "성별 정보 없음"
            })
            ProfileInfoRow("생일", memberInfo.birthDate)
            ProfileInfoRow("MBTI", memberInfo.mbti ?: "MBTI를 선택해주세요")

            Spacer(modifier = Modifier.height(16.dp))

            // 소개
            Text(
                text = "소개",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = memberInfo.introduction ?: "소개를 입력해주세요",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 동행 시속
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "설레일 시속",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${memberInfo.sulrailSpeed} km/s",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 진행바와 기차 아이콘
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 기차 아이콘이 있는 영역
                @Suppress("UnusedBoxWithConstraintsScope")
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                ) {
                    // 기차 아이콘을 현재 속도 위치에 배치
                    val trainPosition = (memberInfo.sulrailSpeed / 300.0).toFloat().coerceIn(0f, 1f)
                    // maxWidth를 사용해서 정확한 위치 계산
                    val offsetX = (maxWidth - 20.dp) * trainPosition
                    Icon(
                        painterResource(R.drawable.ic_train_fill),
                        contentDescription = "기차 아이콘",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(20.dp)
                            .offset(x = offsetX)
                            .align(Alignment.CenterStart)
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // 진행바
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            color = Color.Gray.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = (memberInfo.sulrailSpeed / 300.0).toFloat().coerceIn(0f, 1f))
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 0과 300 눈금과 눈금선 표시
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // 0 km/h
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(6.dp)
                                .background(Color.Gray.copy(alpha = 0.5f))
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "0",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // 300 km/h
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(6.dp)
                                .background(Color.Gray.copy(alpha = 0.5f))
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "300",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

        }
    }
}

@Composable
fun ProfileDetailMannerRating(
    ratings: List<MannerRating>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "받은 매너 평가",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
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
fun ProfileDetailReviewSection(
    reviews: List<TravelReview>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "받은 후기 ${reviews.size}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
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

// Private Helper Composables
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
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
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
private fun ReviewItem(
    review: TravelReview
) {
    Text(
        text = review.content,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurface,
        lineHeight = 20.sp,
        modifier = Modifier.fillMaxWidth()
    )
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

// Sample Data for Preview
private val sampleMemberInfo = MemberInfo(
    userName = "김철수",
    phone = "010-1234-5678",
    profile = "https://example.com/profile.jpg",
    nickname = "철수여행러",
    gender = "MALE",
    birthDate = "1995-03-15",
    introduction = "안녕하세요! 여행을 사랑하는 철수입니다. 새로운 사람들과 함께 즐거운 여행을 만들어가고 싶습니다.",
    mbti = "ENFP",
    sulrailSpeed = 234.5,
    userReviews = emptyList()
)

private val sampleMannerRatings = listOf(
    MannerRating("👍", "좋아요", 15),
    MannerRating("😐", "괜찮아요", 8),
    MannerRating("👎", "별로예요", 2)
)

private val sampleTravelReviews = listOf(
    TravelReview(
        content = "정말 즐거운 여행이었습니다! 친절하시고 배려심이 많으셔서 여행 내내 편했어요. 다음에도 또 함께 여행하고 싶습니다.",
        rating = 5
    ),
    TravelReview(
        content = "시간 약속도 잘 지키시고 여행 계획도 체계적으로 세우셔서 좋았습니다. 추천드려요!",
        rating = 5
    ),
    TravelReview(
        content = "대화가 재미있고 분위기 메이커 역할을 잘해주셨어요. 덕분에 즐거운 여행이었습니다.",
        rating = 4
    )
)

// Previews
@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun ProfileDetailScreenPreview() {
    MaterialTheme {
        ProfileDetailContent(
            uiState = ProfileDetailUiState(
                memberInfo = sampleMemberInfo,
                mannerRatings = sampleMannerRatings,
                receivedReviews = sampleTravelReviews,
                userId = 0L
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileDetailMannerRatingPreview() {
    MaterialTheme {
        ProfileDetailMannerRating(
            ratings = sampleMannerRatings,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileDetailReviewSectionPreview() {
    MaterialTheme {
        ProfileDetailReviewSection(
            reviews = sampleTravelReviews,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileDetailMannerRatingEmptyPreview() {
    MaterialTheme {
        ProfileDetailMannerRating(
            ratings = emptyList(),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileDetailReviewSectionEmptyPreview() {
    SulrailTheme {
        ProfileDetailReviewSection(
            reviews = emptyList(),
            modifier = Modifier.padding(16.dp)
        )
    }
}