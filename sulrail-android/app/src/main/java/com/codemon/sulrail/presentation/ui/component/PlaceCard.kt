package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.domain.entity.place.PlaceCategoryType
import com.google.android.gms.maps.model.LatLng

/**
 * 재사용 가능한 장소 카드 컴포넌트
 * 
 * @param imageUrl 장소 이미지 URL (현재는 미사용, 카테고리별 아이콘 표시)
 * @param name 장소명
 * @param address 주소
 * @param category 장소 카테고리 타입
 * @param tags 태그 리스트
 * @param rating 평점 (nullable)
 * @param reviewCount 리뷰 개수 (기본값: 0)
 * @param distance 거리 정보 (nullable)
 * @param position 위경도 정보 (nullable)
 * @param onCardClick 카드 클릭 시 호출되는 콜백
 * @param onSelectClick "선택" 버튼 클릭 시 호출되는 콜백
 * @param showSelectButton "선택" 버튼 표시 여부 (기본값: true)
 * @param modifier Modifier
 */
@Composable
fun PlaceCard(
    imageUrl: String? = null,
    name: String,
    address: String,
    category: PlaceCategoryType,
    tags: List<String> = emptyList(),
    rating: Float? = null,
    reviewCount: Int = 0,
    distance: String? = null,
    position: LatLng? = null,
    onCardClick: () -> Unit = {},
    onSelectClick: () -> Unit = {},
    showSelectButton: Boolean = true,
    isFocused: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isFocused) 4.dp else 2.dp
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isFocused) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null,
    ) {
        Surface {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // 이미지 (Glide 사용)
                PlaceImageBox(
                    imageUrl = imageUrl,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 장소명
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // 주소
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // 태그들
                    if (tags.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(tags.take(3)) { tag ->
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 평점과 거리
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rating?.let { rating ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_star_fill),
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = String.format("%.1f", rating),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "($reviewCount)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        distance?.let { distance ->
                            Text(
                                text = distance,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // 선택 버튼
                if (showSelectButton) {
                    Button(
                        onClick = onSelectClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(36.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "선택",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

/**
 * 장소 이미지를 표시하는 Box 컴포넌트
 * 이미지가 없거나 로딩 실패 시 로고를 플레이스홀더로 표시
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun PlaceImageBox(
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (!imageUrl.isNullOrBlank()) {
            // 이미지가 있는 경우 Glide로 로드
            GlideImage(
                model = imageUrl,
                contentDescription = "장소 이미지",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            ) {
                // 로딩 중이거나 실패했을 때 표시할 플레이스홀더
                it.placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
            }
        } else {
            // 이미지가 없는 경우 로고 표시
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlaceCardPreview() {
    SulrailTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlaceCard(
                name = "부산 해운대 해수욕장",
                address = "부산광역시 해운대구 해운대해변로 264",
                category = PlaceCategoryType.ATTRACTION,
                tags = listOf("해변", "관광명소", "수영"),
                rating = 4.5f,
                reviewCount = 1250,
                distance = "500m",
                position = LatLng(35.1595, 129.1600),
                isFocused = true,
                onCardClick = { /* 카드 클릭 */ },
                onSelectClick = { /* 선택 버튼 클릭 */ }
            )
            
            PlaceCard(
                name = "밀면의 집",
                address = "부산광역시 해운대구 중동 1394-65",
                category = PlaceCategoryType.RESTAURANT,
                tags = listOf("밀면", "부산맛집", "현지음식"),
                rating = 4.3f,
                reviewCount = 420,
                distance = "200m",
                showSelectButton = false,
                isFocused = false,
                onCardClick = { /* 카드 클릭 */ }
            )
        }
    }
}