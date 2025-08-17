package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.bumptech.glide.integration.compose.placeholder
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitment
import com.codemon.sulrail.presentation.theme.SulrailTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 동행 카드 리스트 (세로 스크롤)
 */
@Composable
fun MateCardList(
    recruitments: List<MateRecruitment>,
    onMateClick: (MateRecruitment) -> Unit,
    onBookmarkClick: (Long) -> Unit,
    showBookmark: Boolean = true
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(recruitments) { recruitment ->
            MateCard(
                recruitment = recruitment,
                onClick = { onMateClick(recruitment) },
                onBookmarkClick = { onBookmarkClick(recruitment.mateRecruitmentId) },
                showBookmark = showBookmark
            )
        }
    }
}

/**
 * 동행 카드 리스트 (가로 스크롤)
 */
@Composable
fun MateCardHorizontalList(
    recruitments: List<MateRecruitment>,
    onMateClick: (MateRecruitment) -> Unit,
    onBookmarkClick: (Long) -> Unit,
    showBookmark: Boolean = true
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(recruitments) { recruitment ->
            MateCard(
                recruitment = recruitment,
                onClick = { onMateClick(recruitment) },
                onBookmarkClick = { onBookmarkClick(recruitment.mateRecruitmentId) },
                showBookmark = showBookmark,
                modifier = Modifier.width(250.dp)
            )
        }
    }
}

/**
 * 동행 카드 컴포넌트
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MateCard(
    recruitment: MateRecruitment,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    showBookmark: Boolean = true,
    modifier: Modifier = Modifier
) {
    val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd")
    val period = "${recruitment.startDate.format(formatter)} ~ ${recruitment.endDate.format(formatter)}"
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box {
            // 배경 이미지
            GlideImage(
                model = recruitment.image,
                contentDescription = "동행 이미지",
                contentScale = ContentScale.Crop,
                loading = placeholder(R.drawable.logo),
                failure = placeholder(R.drawable.logo),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            
            // 그라데이션 오버레이
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.5f)
                            )
                        )
                    )
            )
            
            // 성별 표시 (좌상단)
//            Row(
//                modifier = Modifier
//                    .align(Alignment.TopStart)
//                    .padding(12.dp)
//            ) {
//                Text(
//                    text = when(recruitment.genderFilter){
//                        GenderFilter.MALE -> "남성"
//                        GenderFilter.FEMALE -> "여성"
//                        GenderFilter.ANY -> "혼성"
//                    },
//                    color = Color.White,
//                    style = MaterialTheme.typography.bodySmall,
//                    modifier = Modifier
//                        .background(
//                            MaterialTheme.colorScheme.secondary,
//                            RoundedCornerShape(8.dp)
//                        )
//                        .padding(horizontal = 8.dp, vertical = 4.dp)
//                )
//            }
            
            // 북마크 버튼 (우상단)
            if (showBookmark) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clickable { onBookmarkClick() }
                ) {
                    if (recruitment.bookmark) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bookmark_fill),
                            contentDescription = "북마크",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_bookmark_unfill),
                            contentDescription = "북마크",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            
            // 하단 정보
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = recruitment.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 날짜 정보
                    Image(
                        painter = painterResource(id = R.drawable.calendar),
                        contentDescription = "날짜",
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = period,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 인원수 정보
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "인원수",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${recruitment.maxPeople - recruitment.leftSeat}/${recruitment.maxPeople}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MateCardPreview() {
    SulrailTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 남성 카드
            MateCard(
                recruitment = MateRecruitment(
                    mateRecruitmentId = 1L,
                    title = "제주도 3박 4일 힐링 여행",
                    image = "",
                    startDate = LocalDateTime.now(),
                    endDate = LocalDateTime.now().plusDays(3),
                    regionNames = listOf("제주도"),
                    genderFilter = GenderFilter.MALE,
                    leftSeat = 2,
                    maxPeople = 4,
                    bookmark = false
                ),
                onClick = {},
                onBookmarkClick = {},
                showBookmark = true
            )
            
            // 여성 카드
            MateCard(
                recruitment = MateRecruitment(
                    mateRecruitmentId = 2L,
                    title = "부산 감천문화마을 투어",
                    image = "",
                    startDate = LocalDateTime.now().plusDays(7),
                    endDate = LocalDateTime.now().plusDays(9),
                    regionNames = listOf("부산"),
                    genderFilter = GenderFilter.FEMALE,
                    leftSeat = 3,
                    maxPeople = 6,
                    bookmark = true
                ),
                onClick = {},
                onBookmarkClick = {},
                showBookmark = true
            )
            
            // 혼성 카드 (maxPeople null)
            MateCard(
                recruitment = MateRecruitment(
                    mateRecruitmentId = 3L,
                    title = "강릉 바다와 커피 한 잔",
                    image = "",
                    startDate = LocalDateTime.now().plusDays(14),
                    endDate = LocalDateTime.now().plusDays(16),
                    regionNames = listOf("강릉"),
                    genderFilter = GenderFilter.ANY,
                    leftSeat = 7,
                    maxPeople = 10,
                    bookmark = false
                ),
                onClick = {},
                onBookmarkClick = {},
                showBookmark = true
            )
        }
    }
}