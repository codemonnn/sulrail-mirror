package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.R
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.codemon.sulrail.domain.entity.schedule.AiRecommendedCourse
import com.codemon.sulrail.presentation.theme.SulrailTheme

/**
 * AI 추천 코스 카드 컴포넌트
 * AI가 추천하는 여행 코스를 표시하는 카드 형태의 UI
 */
@Composable
fun AiCourseCard(
    course: AiRecommendedCourse,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(280.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box {
            Column {
                // 배경 이미지 영역
                CourseImageBox(
                    imageUrl = course.imageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = course.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // HOT/NEW 라벨
            if (course.isHot || course.isNew) {
                Card(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    colors = CardDefaults.cardColors(
                        containerColor = if (course.isHot) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (course.isHot) "HOT" else "NEW",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (course.isHot) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * 코스 이미지를 표시하는 Box 컴포넌트
 * 이미지가 없을 경우 그라디언트 배경을 표시
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun CourseImageBox(
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (!imageUrl.isNullOrBlank()) {
            // 이미지가 있는 경우 Glide로 로드
            GlideImage(
                model = imageUrl,
                contentDescription = "여행 코스 이미지",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            ) {
                // 로딩 중이거나 실패했을 때 표시할 플레이스홀더
                it.placeholder(R.drawable.notification_bg)
                    .error(R.drawable.notification_bg)
            }
        } else {
            // 이미지가 없는 경우 그라디언트 배경
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    )
            )
        }
        
        // 이미지 위에 약간의 오버레이 효과 (텍스트 가독성 향상을 위해)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.1f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                        )
                    )
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AiCourseCardHotPreview() {
    SulrailTheme {
        val sampleCourse = AiRecommendedCourse(
            id = "1",
            title = "부산 바다 여행",
            route = "구미 -> 부산",
            duration = "2박 3일",
            description ="구미에서 부산 가는 여행",
            isHot = true,
            isNew = false,
            imageUrl = "https://picsum.photos/280/140?random=1"
        )
        
        AiCourseCard(
            course = sampleCourse,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AiCourseCardNewPreview() {
    SulrailTheme {
        val sampleCourse = AiRecommendedCourse(
            id = "2",
            title = "제주도 힐링 여행",
            route = "구미 -> 제주",
            duration = "3박 4일",
            description ="구미에서 제주 가는 여행",
            isHot = false,
            isNew = true
        )
        
        AiCourseCard(
            course = sampleCourse,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AiCourseCardNormalPreview() {
    SulrailTheme {
        val sampleCourse = AiRecommendedCourse(
            id = "3",
            title = "경주 역사 문화 탐방 긴 제목 테스트",
            route = "구미 -> 경주",
            duration = "1박 2일",
            description ="구미에서 경주 가는 여행",
            isHot = false,
            isNew = false
        )
        
        AiCourseCard(
            course = sampleCourse,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AiCourseCardWithImagePreview() {
    SulrailTheme {
        val sampleCourse = AiRecommendedCourse(
            id = "4",
            title = "강릉 바다 여행",
            route = "서울 -> 강릉",
            duration = "1박 2일",
            description = "서울에서 강릉 가는 여행",
            isHot = false,
            isNew = false,
            imageUrl = "https://drive.google.com/uc?export=view&id=13kTQbYybAQuFPprX06-suNiZUAllVJBZ"
        )
        
        AiCourseCard(
            course = sampleCourse,
            onClick = {}
        )
    }
}