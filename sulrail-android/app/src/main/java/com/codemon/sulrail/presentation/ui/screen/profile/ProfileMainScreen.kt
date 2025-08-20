package com.codemon.sulrail.presentation.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.ui.component.ErrorMessage
import com.codemon.sulrail.domain.entity.member.MemberInfo
import com.codemon.sulrail.domain.entity.member.UserReview
import com.codemon.sulrail.presentation.theme.SulrailTheme

@Composable
fun ProfileMainScreen(
    navController: NavController,
    viewModel: ProfileMainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        ProfileMainScreenContent(navController, uiState, viewModel)
    }

    // 에러 처리
    uiState.errorMessage?.let { message ->
        ErrorMessage(
            errorMessage = message,
            onErrorCleared = { viewModel.clearError() }
        )
    }
}

@Composable
private fun ProfileGreetingSection(uistate: ProfileMainUiState) {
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
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "안녕하세요, ${uistate.memberInfo.nickname}님",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "오늘 새로운 여행을 떠나볼까요?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun UserProfileSection(
    navController: NavController,
    uiState: ProfileMainUiState,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    navController.navigate("profile_detail/${uiState.userId}")
                },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 프로필 이미지
                    ProfileImage(
                        imageUrl = uiState.memberInfo.profile,
                        nickname = uiState.memberInfo.nickname,
                        size = 60.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    // 프로필 정보
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = uiState.memberInfo.nickname,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row {
                            Text(
                                text = "성별",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when(uiState.memberInfo.gender){
                                    "MALE" -> "남성"
                                    "FEMALE" -> "여성"
                                    else -> "성별 정보 없음"
                                },
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row {
                            Text(
                                text = "생일",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.memberInfo.birthDate,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row {
                            Text(
                                text = "MBTI",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.memberInfo.mbti ?: "MBTI를 선택해주세요",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    // 화살표 아이콘
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "프로필 보기",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                // 동행 시속 표시 (ProfileDetail 참고)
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
                        text = "${uiState.memberInfo.sulrailSpeed} km/s",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // 진행바와 기차 아이콘 (ProfileDetail 참고)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                ) {
                    val trainPosition = (uiState.memberInfo.sulrailSpeed / 300.0).toFloat().coerceIn(0f, 1f)
                    val offsetX = (maxWidth - 20.dp) * trainPosition
                    Icon(
                        painterResource(com.codemon.sulrail.R.drawable.ic_train_fill),
                        contentDescription = "기차 아이콘",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(20.dp)
                            .offset(x = offsetX)
                            .align(Alignment.CenterStart)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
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
                            .fillMaxWidth(fraction = (uiState.memberInfo.sulrailSpeed / 300.0).toFloat().coerceIn(0f, 1f))
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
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
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun ProfileImage(
    imageUrl: String?,
    nickname: String,
    size: androidx.compose.ui.unit.Dp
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
            it.error(R.drawable.logo)
                .placeholder(R.drawable.logo)
        }
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nickname.firstOrNull()?.toString() ?: "?",
                color = Color.White,
                fontSize = (size.value * 0.4).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StampSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎫", fontSize = 20.sp, modifier = Modifier.padding(end = 8.dp))
                    Text(
                        text = "여행하며 수집한 스탬프를 확인해보세요",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "여행 스탬프 컨텐츠가 여기에 표시됩니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReviewSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📝", fontSize = 20.sp, modifier = Modifier.padding(end = 8.dp))
                        Text(
                            text = "방문지에 대한 리뷰를 남겨주세요",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "다른 여행자들에게 도움이 되는 후기를 공유해보세요",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "작성할 리뷰 목록이 여기에 표시됩니다",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun LogoutSection(
    navController: NavController, 
    uiState: ProfileMainUiState,
    viewModel: ProfileMainViewModel
) {
    // 로그아웃 성공 시 처리
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            // 로그인 화면으로 이동 (네비게이션 스택 클리어)
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (uiState.isLogoutLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "로그아웃 중...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Text(
                text = "로그아웃",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.clickable(
                    enabled = !uiState.isLogoutLoading
                ) {
                    viewModel.logout()
                }
            )
        }
    }
}

// ==================== PREVIEW FUNCTIONS ====================

@Preview(showBackground = true)
@Composable
private fun StampSectionPreview() {
    SulrailTheme {
        StampSection()
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewSectionPreview() {
    SulrailTheme {
        ReviewSection()
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileGreetingSectionPreview() {
    SulrailTheme {
        ProfileGreetingSection(
            ProfileMainUiState(
                memberInfo = MemberInfo(
                    userName = "김여행",
                    phone = "010-1234-5678",
                    profile = "",
                    nickname = "여행러버",
                    gender = "FEMALE",
                    birthDate = "1990-01-01",
                    introduction = "여행을 좋아하는 사람입니다!",
                    mbti = "ENFP",
                    sulrailSpeed = 150.0,
                    userReviews = listOf(
                        UserReview(content = "좋은 여행이었습니다!", rating = 5),
                        UserReview(content = "또 가고 싶어요", rating = 4)
                    )
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun UserProfileSectionPreview() {
    SulrailTheme {
        UserProfileSection(
            navController = rememberNavController(),
            uiState = ProfileMainUiState(
                userId = 1L,
                memberInfo = MemberInfo(
                    userName = "김여행",
                    phone = "010-1234-5678",
                    profile = "",
                    nickname = "여행러버",
                    gender = "FEMALE",
                    birthDate = "1990-01-01",
                    introduction = "여행을 좋아하는 사람입니다!",
                    mbti = "ENFP",
                    sulrailSpeed = 150.0,
                    userReviews = listOf(
                        UserReview(content = "좋은 여행이었습니다!", rating = 5),
                        UserReview(content = "또 가고 싶어요", rating = 4)
                    )
                )
            )
        )
    }
}

@Composable
private fun ProfileMainScreenContent(
    navController: NavController,
    uiState: ProfileMainUiState,
    viewModel: ProfileMainViewModel
) {
    Column (
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        ProfileGreetingSection(uiState)
        Spacer(modifier = Modifier.height(12.dp))
        UserProfileSection(
            navController,
            uiState,
        )
        Spacer(modifier = Modifier.height(12.dp))
        StampSection()
        Spacer(modifier = Modifier.height(12.dp))
        ReviewSection()
        Spacer(modifier = Modifier.height(12.dp))
        LogoutSection(navController, uiState, viewModel)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun LogoutSectionPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "로그아웃",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.clickable { /* Preview - no action */ }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProfileMainScreenPreview() {
    SulrailTheme {
        Column (
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            ProfileGreetingSection(ProfileMainUiState(
                userId = 1L,
                memberInfo = MemberInfo(
                    userName = "김여행",
                    phone = "010-1234-5678",
                    profile = "",
                    nickname = "여행러버",
                    gender = "FEMALE",
                    birthDate = "1990-01-01",
                    introduction = "여행을 좋아하는 사람입니다!",
                    mbti = "ENFP",
                    sulrailSpeed = 150.0,
                    userReviews = listOf(
                        UserReview(content = "좋은 여행이었습니다!", rating = 5),
                        UserReview(content = "또 가고 싶어요", rating = 4)
                    )
                )
            ))
            Spacer(modifier = Modifier.height(12.dp))
            UserProfileSection(
                navController = rememberNavController(),
                uiState = ProfileMainUiState(
                    userId = 1L,
                    memberInfo = MemberInfo(
                        userName = "김여행",
                        phone = "010-1234-5678",
                        profile = "",
                        nickname = "여행러버",
                        gender = "FEMALE",
                        birthDate = "1990-01-01",
                        introduction = "여행을 좋아하는 사람입니다!",
                        mbti = "ENFP",
                        sulrailSpeed = 150.0,
                        userReviews = listOf(
                            UserReview(content = "좋은 여행이었습니다!", rating = 5),
                            UserReview(content = "또 가고 싶어요", rating = 4)
                        )
                    )
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            StampSection()
            Spacer(modifier = Modifier.height(12.dp))
            ReviewSection()
            Spacer(modifier = Modifier.height(12.dp))
            LogoutSectionPreview()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}