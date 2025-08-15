package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.theme.crown
import java.time.format.DateTimeFormatter
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun MateDetailScreen(
    navController: NavController,
    onCompleteMateJoin: (Long) -> Unit,
    viewModel: MateDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    MateDetailScreenContent(
        navController = navController,
        uiState = uiState,
        onCompleteMateJoin = onCompleteMateJoin,
        viewModel = viewModel
    )
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MateDetailScreenContent(
    navController: NavController,
    uiState: MateDetailUiState,
    onCompleteMateJoin: (Long) -> Unit,
    viewModel: MateDetailViewModel? = null
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel?.clearError()
        }
    }

    LaunchedEffect(uiState.isJoinSuccess) {
        if (uiState.isJoinSuccess) {
            uiState.chatRoomId?.let { chatRoomId ->
                viewModel?.clearJoinSuccess()
                onCompleteMateJoin(chatRoomId)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding()),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            uiState.mateDetail?.let { detail ->
                Box(modifier = Modifier.fillMaxSize()) {
                    // Hero 이미지 + 오버레이 정보 + 네비게이션
                    Box {
                        GlideImage(
                            model = detail.image,
                            contentDescription = "동행 이미지",
                            contentScale = ContentScale.Crop,
                            loading = placeholder(R.drawable.logo),
                            failure = placeholder(R.drawable.logo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                        )
                        
                        // 상단 네비게이션 (뒤로가기 + 북마크)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { navController.navigateUp() },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "뒤로가기",
                                    tint = Color.White
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel?.toggleBookmark() ?: Unit },
                            ) {
                                Icon(
                                    imageVector = if (detail.bookmark) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "북마크",
                                    tint = if (detail.bookmark) MaterialTheme.colorScheme.primary else Color.White
                                )
                            }
                        }
                        // 오버레이 정보
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                                        startY = 0f,
                                        endY = 600f
                                    )
                                )
                                .padding(top = 24.dp, bottom = 32.dp, start = 8.dp, end = 8.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = detail.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${detail.startDate.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))} ~ ${detail.endDate.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = detail.regionNames.joinToString(", "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    // 메인 내용 영역 (모집 조건, 상세 내용, 게스트)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 240.dp)
                            .background(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                            )
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 24.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            // 모집 조건 영역
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.primary,
                                                    CircleShape
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "모집 조건",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        RecruitmentInfoItem(
                                            title = "현재 인원",
                                            value = "${detail.guests.size + 1}/${detail.maxPeople ?: "10"}",
                                            modifier = Modifier.weight(1f)
                                        )
                                        RecruitmentInfoItem(
                                            title = "성별",
                                            value = when (detail.genderFilter) {
                                                GenderFilter.MALE -> "남성"
                                                GenderFilter.FEMALE -> "여성"
                                                GenderFilter.ANY -> "성별무관"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        RecruitmentInfoItem(
                                            title = "나이",
                                            value = if (detail.minimumAgeFilter != null || detail.maximumAgeFilter != null) {
                                                "${detail.minimumAgeFilter ?: "제한없음"} ~ ${detail.maximumAgeFilter ?: "제한없음"}세"
                                            } else {
                                                "제한없음"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        RecruitmentInfoItem(
                                            title = "예상 경비",
                                            value = detail.budget?.let {
                                                NumberFormat.getNumberInstance(Locale.KOREA).format(it) + "원"
                                            } ?: "미정",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (detail.travelStyle != null) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = "여행 스타일", 
                                            style = MaterialTheme.typography.bodySmall, 
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = when (detail.travelStyle) {
                                                    TravelStyle.RELAXED -> "🧘 휴식"
                                                    TravelStyle.ACTIVE -> "🏃 활동"
                                                    TravelStyle.CULTURAL -> "🏛️ 문화"
                                                    TravelStyle.FOODIE -> "🍽️ 맛집"
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            // 상세 내용 영역
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.secondary,
                                                    CircleShape
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "상세 내용",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = detail.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.4f
                                    )
                                }
                            }
                        }
                        item {
                            // 함께하는 사람들 영역 (호스트 + 게스트)
                            val allMembers = listOf(detail.host) + detail.guests
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(20.dp),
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .background(
                                                        MaterialTheme.colorScheme.tertiary,
                                                        CircleShape
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "함께하는 사람들",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(allMembers) { member ->
                                            val isHost = member.id == detail.host.id
                                            MemberProfile(member = member, isHost = isHost)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // 하단 버튼 (모집이 마감되지 않은 경우에만 표시)
                    if (!detail.isClosed) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            when {
                                uiState.isHost -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "내가 모집한 동행입니다",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                                uiState.isGuest -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "이미 참여 중인 동행입니다",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                                uiState.isApplied -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "참여 신청 대기 중...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { viewModel?.joinMateRecruitment() ?: Unit },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !uiState.isJoining,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        contentPadding = PaddingValues(vertical = 16.dp)
                                    ) {
                                        if (uiState.isJoining) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "참여 중...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        } else {
                                            Text(
                                                text = "이 여행에 함께 할래요!",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalGlideComposeApi::class)
@Composable
fun MateDetailContent(
    detail: MateRecruitmentDetail,
    onPlanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // 이미지 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                GlideImage(
                    model = detail.image,
                    contentDescription = "동행 이미지",
                    contentScale = ContentScale.Crop,
                    loading = placeholder(R.drawable.logo),
                    failure = placeholder(R.drawable.logo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
        }

        item {
            // 제목 및 기본 정보 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = detail.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 여행 기간
                    InfoRow(
                        icon = Icons.Default.DateRange,
                        label = "여행 기간",
                        value = "${detail.startDate.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))} ~ ${
                            detail.endDate.format(
                                DateTimeFormatter.ofPattern("yyyy.MM.dd")
                            )
                        }"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 여행 지역
                    InfoRow(
                        icon = Icons.Default.LocationOn,
                        label = "여행 지역",
                        value = detail.regionNames.joinToString(", ")
                    )
                }
            }
        }

        item {
            // 모집 조건 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "모집 조건",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "모집 인원",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${detail.guests.size + 1}/${detail.maxPeople ?: "제한없음"}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "성별",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = when (detail.genderFilter) {
                                    GenderFilter.MALE -> "남성"
                                    GenderFilter.FEMALE -> "여성"
                                    GenderFilter.ANY -> "성별무관"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "나이 제한",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (detail.minimumAgeFilter != null || detail.maximumAgeFilter != null) {
                                    "${detail.minimumAgeFilter ?: "제한없음"} ~ ${detail.maximumAgeFilter ?: "제한없음"}세"
                                } else {
                                    "나이 제한없음"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "예상 경비",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = detail.budget?.let {
                                    NumberFormat.getNumberInstance(Locale.KOREA).format(it) + "원"
                                } ?: "미정",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (detail.travelStyle != null) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "여행 스타일",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = when (detail.travelStyle) {
                                    TravelStyle.RELAXED -> "휴식"
                                    TravelStyle.ACTIVE -> "활동"
                                    TravelStyle.CULTURAL -> "문화"
                                    TravelStyle.FOODIE -> "맛집"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        item {
            // 내용 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "상세 내용",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = detail.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                    )
                }
            }
        }

        if (detail.guests.isNotEmpty()) {
            item {
                // 참여 게스트 카드
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "참여 게스트",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${detail.guests.size}명",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(detail.guests) { guest ->
                                GuestProfile(guest = guest)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecruitmentInfoItem(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MemberProfile(
    member: BasicMember,
    isHost: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            // 프로필 이미지
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape
                    )
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (member.profile != null) {
                    GlideImage(
                        model = member.profile,
                        contentDescription = "${member.nickname} 프로필",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    ) {
                        it.placeholder(R.drawable.logo)
                            .error(R.drawable.logo)
                            .fallback(R.drawable.logo)
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // 호스트 왕관 표시
            if (isHost) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_crown_fill),
                    contentDescription = "호스트",
                    tint = crown,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = member.nickname,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GuestProfile(
    guest: BasicMember,
    modifier: Modifier = Modifier
) {
    MemberProfile(member = guest, isHost = false, modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun MateDetailScreenPreview() {
    val dummyMember = BasicMember(
        id = 1L,
        nickname = "여행러",
        profile = null
    )
    val dummyDetail = MateRecruitmentDetail(
        mateRecruitmentId = 1L,
        title = "제주도 한 바퀴 동행 구해요!",
        content = "제주도에서 3박 4일 동안 맛집, 관광, 휴식 모두 즐길 분 구합니다!",
        image = "",
        startPlanId = null,
        endPlanId = null,
        startDate = java.time.LocalDate.now(),
        endDate = java.time.LocalDate.now().plusDays(3),
        maxPeople = 4,
        genderFilter = GenderFilter.ANY,
        minimumAgeFilter = 20,
        maximumAgeFilter = 35,
        budget = 300000,
        travelStyle = TravelStyle.RELAXED,
        isClosed = false,
        isApplied = false,
        createdAt = java.time.LocalDateTime.now(),
        updatedAt = java.time.LocalDateTime.now(),
        bookmark = false,
        host = dummyMember,
        guests = listOf(
            dummyMember.copy(id = 2, nickname = "동행1"),
            dummyMember.copy(id = 3, nickname = "동행2")
        ),
        regionNames = listOf("제주도", "서귀포")
    )
    val dummyUiState = MateDetailUiState(
        mateRecruitmentId = 1L,
        isLoading = false,
        mateDetail = dummyDetail,
        isHost = false,
        isGuest = false,
        isApplied = false,
        isJoining = false,
        isJoinSuccess = false
    )

    SulrailTheme {
        MateDetailScreenContent(
            navController = androidx.navigation.compose.rememberNavController(),
            uiState = dummyUiState,
            onCompleteMateJoin = {},
            viewModel = null
        )
    }
}