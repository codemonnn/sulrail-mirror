package com.codemon.sulrail.presentation.ui.screen.place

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.domain.entity.place.Review
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 장소 상세보기 화면
 */
@Composable
fun PlaceDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: PlaceDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 탭 클릭으로 인한 스크롤 중인지 추적
    var isScrollingFromTabClick by remember { mutableStateOf(false) }

    // 스크롤 위치 감지하여 탭 자동 변경 (탭 클릭으로 인한 스크롤이 아닐 때만)
    LaunchedEffect(listState) {
        snapshotFlow { 
            listState.firstVisibleItemIndex to listState.isScrollInProgress 
        }.collect { (firstVisibleItemIndex, isScrolling) ->
            if (!isScrollingFromTabClick && !isScrolling) {
                val newTab = when (firstVisibleItemIndex) {
                    0 -> PlaceDetailTab.PRICE_INFO
                    1 -> PlaceDetailTab.REVIEWS
                    else -> PlaceDetailTab.PRICE_INFO
                }
                
                if (newTab != uiState.selectedTab) {
                    viewModel.selectTab(newTab)
                }
            }
            
            // 스크롤이 끝나면 플래그 리셋
            if (!isScrolling) {
                isScrollingFromTabClick = false
            }
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "장소 상세",
                onNavigationClick = onNavigateBack,
                showNavigationIcon = true
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(top = paddingValues.calculateTopPadding())
            ) {
                // 장소 헤더 (이미지 + 정보)
                uiState.placeDetail?.let { placeDetail ->
                    PlaceHeaderCard(
                        image = placeDetail.image ?: "",
                        placeName = placeDetail.name,
                        category = placeDetail.category,
                        address = placeDetail.streetAddress ?: "주소 정보 없음",
                        isLiked = uiState.isLiked,
                        likeCount = uiState.likeCount,
                        onLikeClick = viewModel::toggleLike
                    )
                }

                // 메뉴/리뷰 탭
                TabRow(
                    selectedTabIndex = uiState.selectedTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab.ordinal]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PlaceDetailTab.values().forEach { tab ->
                        val tabText = when (tab) {
                            PlaceDetailTab.REVIEWS -> "${tab.displayName} ${uiState.reviewCount}"
                            else -> tab.displayName
                        }

                        Tab(
                            selected = uiState.selectedTab == tab,
                            onClick = {
                                viewModel.selectTab(tab)
                                isScrollingFromTabClick = true
                                // 탭 클릭 시 해당 섹션으로 스크롤
                                coroutineScope.launch {
                                    when (tab) {
                                        PlaceDetailTab.PRICE_INFO -> listState.animateScrollToItem(0)
                                        PlaceDetailTab.REVIEWS -> listState.animateScrollToItem(1)
                                    }
                                }
                            },
                            text = {
                                Text(
                                    text = tabText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (uiState.selectedTab == tab) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        )
                    }
                }

                // 섹션 컨텐츠
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 가격 정보 섹션
                    item {
                        MenuSection(
                            menuItems = uiState.menuItems,
                            showAllMenus = uiState.showAllMenus,
                            maxMenuItemsToShow = uiState.maxMenuItemsToShow,
                            onShowMoreClick = viewModel::toggleShowAllMenus
                        )
                    }

                    // 리뷰 섹션
                    item {
                        ReviewSection(
                            reviews = uiState.reviews,
                            reviewCount = uiState.reviewCount,
                            showAllReviews = uiState.showAllReviews,
                            maxReviewsToShow = uiState.maxReviewsToShow,
                            onShowMoreClick = viewModel::toggleShowAllReviews,
                            onReviewLikeClick = viewModel::toggleReviewRecommend
                        )
                    }
                }
            }
        }
    }
}

/**
 * 장소 헤더 카드 (이미지 + 기본 정보 + 좋아요)
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun PlaceHeaderCard(
    image: String,
    placeName: String,
    category: String,
    address: String,
    isLiked: Boolean,
    likeCount: Int,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // 이미지 영역
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            GlideImage(
                model = image,
                contentDescription = "장소 이미지",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = placeholder(R.drawable.logo),
                failure = placeholder(R.drawable.logo)
            )
        }
        
        // 장소 정보 영역
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = placeName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 메뉴/리뷰 섹션 카드
 */
@Composable
fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
    showMoreButton: Boolean = false,
    onShowMoreClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        content()
    }
}

/**
 * 메뉴 아이템 행
 */
@Composable
fun MenuItemRow(
    menuName: String,
    price: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = menuName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${String.format("%,d", price)}원",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * 리뷰 아이템 행
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ReviewItemRow(
    userName: String,
    userProfile: String? = null,
    rating: Float,
    content: String,
    date: String,
    images: List<String> = emptyList(),
    isVerified: Boolean = false,
    likeCount: Int = 0,
    isLiked: Boolean = false,
    onLikeClick: () -> Unit = {},
    onImageClick: (List<String>, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (userProfile != null && userProfile.isNotEmpty()) {
                    GlideImage(
                        model = userProfile,
                        contentDescription = "프로필 이미지",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = placeholder {
                            Text(
                                text = userName.take(1),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        failure = placeholder {
                            Text(
                                text = userName.take(1),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    )
                } else {
                    Text(
                        text = userName.take(1),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isVerified) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(id = R.drawable.verify),
                            contentDescription = "인증 뱃지",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (index < rating.toInt()) Color(0xFFFFC107) else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        // 리뷰 이미지들 (있는 경우)
        if (images.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ) {
                itemsIndexed(images) { index, imageUrl ->
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onImageClick(images, index) }
                    ) {
                        GlideImage(
                            model = imageUrl,
                            contentDescription = "리뷰 이미지",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = placeholder(R.drawable.logo),
                            failure = placeholder(R.drawable.logo)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 좋아요 버튼
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onLikeClick() }
        ) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                contentDescription = "좋아요",
                tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = likeCount.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 이미지 확대 보기 Dialog
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ImageViewerDialog(
    images: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    var currentIndex by remember { mutableStateOf(initialIndex) }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            // 현재 이미지 표시
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { /* 이미지 클릭 시 Dialog 닫히지 않도록 */ },
                contentAlignment = Alignment.Center
            ) {
                GlideImage(
                    model = images[currentIndex],
                    contentDescription = "확대된 리뷰 이미지 ${currentIndex + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                    loading = placeholder(R.drawable.logo),
                    failure = placeholder(R.drawable.logo)
                )
                
            }
            
            // 이미지 개수가 여러 개인 경우 좌우 화살표 버튼
            if (images.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 이전 버튼
                    if (currentIndex > 0) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.Black.copy(alpha = 0.5f))
                                .clickable { currentIndex-- },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_back_fill),
                                contentDescription = "이전 이미지",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                    
                    // 다음 버튼
                    if (currentIndex < images.size - 1) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.Black.copy(alpha = 0.5f))
                                .clickable { currentIndex++ },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_back_fill),
                                contentDescription = "다음 이미지",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(32.dp)
                                    .rotate(180f)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            }
        }
    }
}

/**
 * 메뉴 섹션
 */
@Composable
fun MenuSection(
    menuItems: List<MenuItem>,
    showAllMenus: Boolean,
    maxMenuItemsToShow: Int,
    onShowMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val menuItemsToShow = if (showAllMenus) {
        menuItems
    } else {
        menuItems.take(maxMenuItemsToShow)
    }
    val shouldShowMoreButton = menuItems.size > maxMenuItemsToShow && !showAllMenus

    SectionCard(
        title = "가격 정보",
        showMoreButton = shouldShowMoreButton,
        onShowMoreClick = onShowMoreClick,
        content = {
            if (menuItems.isEmpty()) {
                Text(
                    text = "현재 등록된 가격 정보가 없습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                Column {
                    menuItemsToShow.forEach { menuItem ->
                        MenuItemRow(
                            menuName = menuItem.name,
                            price = menuItem.price
                        )
                    }
                }
            }
        },
        modifier = modifier
    )
}

/**
 * 리뷰 섹션
 */
@Composable
fun ReviewSection(
    reviews: List<Review>,
    reviewCount: Int,
    showAllReviews: Boolean,
    maxReviewsToShow: Int,
    onShowMoreClick: () -> Unit,
    onReviewLikeClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val reviewsToShow = if (showAllReviews) {
        reviews
    } else {
        reviews.take(maxReviewsToShow)
    }
    val shouldShowMoreButton = reviews.size > maxReviewsToShow && !showAllReviews

    SectionCard(
        title = "리뷰 $reviewCount",
        showMoreButton = shouldShowMoreButton,
        onShowMoreClick = onShowMoreClick,
        content = {
            if (reviews.isEmpty()) {
                Text(
                    text = "등록된 리뷰가 없습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                var selectedImageInfo by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
                
                Column {
                    reviewsToShow.forEach { review ->
                        ReviewItemRow(
                            userName = review.reviewer.nickname,
                            userProfile = review.reviewer.profile,
                            rating = review.rating.toFloat(),
                            content = review.content,
                            date = review.startDate.toString(),
                            images = review.images,
                            isVerified = review.isVerified,
                            likeCount = review.likeCount,
                            isLiked = review.isLiked,
                            onLikeClick = { onReviewLikeClick(review.reviewId) },
                            onImageClick = { images, index -> 
                                selectedImageInfo = Pair(images, index)
                            }
                        )
                    }
                }
                
                // 이미지 확대 보기 Dialog
                selectedImageInfo?.let { (images, index) ->
                    ImageViewerDialog(
                        images = images,
                        initialIndex = index,
                        onDismiss = { selectedImageInfo = null }
                    )
                }
            }
        },
        modifier = modifier
    )
}

// Preview 섹션
@Preview(name = "메뉴 섹션 - 데이터 있음", showBackground = true)
@Composable
fun MenuSectionWithDataPreview() {
    MaterialTheme {
        MenuSection(
            menuItems = listOf(
                MenuItem("로제마라샹궈", 35000),
                MenuItem("마라전골", 32000),
                MenuItem("음료", 2000),
                MenuItem("토마토달걀볶음", 13000),
                MenuItem("김치찌개", 8000),
                MenuItem("된장찌개", 7500),
                MenuItem("부대찌개", 9000),
                MenuItem("비빔밥", 8500),
                MenuItem("불고기", 12000)
            ),
            showAllMenus = false,
            maxMenuItemsToShow = 5,
            onShowMoreClick = {}
        )
    }
}

@Preview(name = "메뉴 섹션 - 데이터 없음", showBackground = true)
@Composable
fun MenuSectionEmptyPreview() {
    MaterialTheme {
        MenuSection(
            menuItems = emptyList(),
            showAllMenus = false,
            maxMenuItemsToShow = 5,
            onShowMoreClick = {}
        )
    }
}

@Preview(name = "리뷰 섹션 - 데이터 있음", showBackground = true)
@Composable
fun ReviewSectionWithDataPreview() {
    MaterialTheme {
        ReviewSection(
            reviews = listOf(
                Review(
                    reviewId = 1,
                    content = "맛있어요! 마라샹궈가 정말 맛있고 매운맛도 적당합니다.",
                    rating = 5,
                    startDate = LocalDate.now(),
                    images = emptyList(),
                    isVerified = true,
                    createdAt = LocalDateTime.now(),
                    likeCount = 12,
                    isLiked = true,
                    reviewer = BasicMember(
                        id = 1,
                        nickname = "김철수",
                        profile = ""
                    )
                ),
                Review(
                    reviewId = 2,
                    content = "분위기도 좋고 서비스도 친절해요.",
                    rating = 4,
                    startDate = LocalDate.now().minusDays(1),
                    createdAt = LocalDateTime.now().minusDays(1),
                    images = emptyList(),
                    isVerified = false,
                    likeCount = 5,
                    isLiked = false,
                    reviewer = BasicMember(
                        id = 2,
                        nickname = "이영희",
                        profile = null
                    )
                )
            ),
            reviewCount = 2,
            showAllReviews = false,
            maxReviewsToShow = 5,
            onShowMoreClick = {},
            onReviewLikeClick = {}
        )
    }
}

@Preview(name = "리뷰 섹션 - 데이터 없음", showBackground = true)
@Composable
fun ReviewSectionEmptyPreview() {
    MaterialTheme {
        ReviewSection(
            reviews = emptyList(),
            reviewCount = 0,
            showAllReviews = false,
            maxReviewsToShow = 5,
            onShowMoreClick = {},
            onReviewLikeClick = {}
        )
    }
}

@Preview(name = "장소 헤더 카드", showBackground = true)
@Composable
fun PlaceHeaderCardPreview() {
    MaterialTheme {
        PlaceHeaderCard(
            image = "",
            placeName = "나눌터",
            category = "백반/한정식",
            address = "전라남도 순천시 팔마1길 4",
            isLiked = false,
            likeCount = 127,
            onLikeClick = {}
        )
    }
}

@Preview(name = "메뉴 아이템 행", showBackground = true)
@Composable
fun MenuItemRowPreview() {
    MaterialTheme {
        Column {
            MenuItemRow(
                menuName = "로제마라샹궈",
                price = 35000
            )
            MenuItemRow(
                menuName = "마라전골",
                price = 32000
            )
            MenuItemRow(
                menuName = "음료",
                price = 2000
            )
        }
    }
}

@Preview(name = "리뷰 아이템 행", showBackground = true)
@Composable
fun ReviewItemRowPreview() {
    MaterialTheme {
        ReviewItemRow(
            userName = "김철수",
            userProfile = null,
            rating = 5f,
            content = "맛있어요! 마라샹궈가 정말 맛있고 매운맛도 적당합니다. 분위기도 좋고 서비스도 친절해요.",
            date = "2024-01-15",
            images = emptyList(),
            isVerified = true,
            likeCount = 12,
            isLiked = true,
            onLikeClick = {},
            onImageClick = { _, _ -> }
        )
    }
}