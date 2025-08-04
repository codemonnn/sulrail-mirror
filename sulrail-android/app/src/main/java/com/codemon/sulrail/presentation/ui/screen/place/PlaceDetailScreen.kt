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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import kotlinx.coroutines.launch

/**
 * 장소 상세보기 화면
 */
@Composable
fun PlaceDetailScreen(
    placeId: String,
    onNavigateBack: () -> Unit,
    viewModel: PlaceDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(placeId) {
        viewModel.loadPlaceDetail(placeId)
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
                title = "상세보기",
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
                    .padding(paddingValues)
            ) {
                // 장소 헤더 (이미지 + 정보)
                PlaceHeaderCard(
                    image = uiState.image,
                    placeName = uiState.placeName,
                    category = uiState.category,
                    address = uiState.address,
                    isLiked = uiState.isLiked,
                    likeCount = uiState.likeCount,
                    onLikeClick = viewModel::toggleLike
                )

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
                        val menuItemsToShow = if (uiState.showAllMenus) {
                            uiState.menuItems
                        } else {
                            uiState.menuItems.take(uiState.maxMenuItemsToShow)
                        }
                        val shouldShowMoreButton = uiState.menuItems.size > uiState.maxMenuItemsToShow && !uiState.showAllMenus

                        SectionCard(
                            title = "메뉴",
                            showMoreButton = shouldShowMoreButton,
                            onShowMoreClick = viewModel::toggleShowAllMenus,
                            content = {
                                Column {
                                    menuItemsToShow.forEach { menuItem ->
                                        MenuItemRow(
                                            menuName = menuItem.name,
                                            price = menuItem.price
                                        )
                                    }
                                }
                            }
                        )
                    }

                    // 리뷰 섹션
                    item {
                        val reviewsToShow = if (uiState.showAllReviews) {
                            uiState.reviews
                        } else {
                            uiState.reviews.take(uiState.maxReviewsToShow)
                        }
                        val shouldShowMoreButton = uiState.reviews.size > uiState.maxReviewsToShow && !uiState.showAllReviews

                        SectionCard(
                            title = "리뷰 ${uiState.reviewCount}",
                            showMoreButton = shouldShowMoreButton,
                            onShowMoreClick = viewModel::toggleShowAllReviews,
                            content = {
                                Column {
                                    reviewsToShow.forEach { review ->
                                        ReviewItemRow(
                                            userName = review.userName,
                                            rating = review.rating,
                                            content = review.content,
                                            date = review.date,
                                            images = review.images
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 테스트용 Screen
 */
@Composable
fun placeDetailScreenTest() {
    var uiState by remember { mutableStateOf(PlaceDetailUiState(
        placeId = "1",
        placeName = "떡볶이 참 잘하는 집",
        category = "음식점",
        address = "부산광역시 수영구",
        image = "",
        currentImageIndex = 0,
        isLiked = false,
        likeCount = 4,
        selectedTab = PlaceDetailTab.PRICE_INFO,
        menuItems = listOf(
            MenuItem("즉석떡볶이 2인분", 12000),
            MenuItem("김밥", 3000),
            MenuItem("라면", 4000),
            MenuItem("튀김", 2000)
        ),
        reviews = listOf(
            Review(
                id = "1",
                userName = "석남",
                rating = 5f,
                content = "여행중 두번이나 갔음\n\n첫번째 방문\n...더보기",
                date = "2023년 5월 여행",
                images = listOf("logo1", "logo2", "logo3", "logo4", "logo5", "logo6")
            ),
            Review(
                id = "2",
                userName = "민지님",
                rating = 4f,
                content = "가서 어떻게 준 우리집 밑전만 맞지만 떡볶이가 정말 맛있어요. 기계 근처에 집간장 좋고, 어떻게 추천 할 건 같아요.",
                date = "2023년 6월 여행",
                images = listOf("logo1", "logo2", "logo3", "logo4")
            )
        ),
        reviewCount = 2,
        showAllMenus = false,
        showAllReviews = false
    )) }

    SulrailTheme {
        Scaffold(
            topBar = {
                CenterAlignedAppBar(
                    title = "상세보기",
                    onNavigationClick = {},
                    showNavigationIcon = true
                )
            }
        ) { paddingValues ->
            val listState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
            ) {
                // 장소 헤더 (이미지 + 정보)
                PlaceHeaderCard(
                    image = uiState.image,
                    placeName = uiState.placeName,
                    category = uiState.category,
                    address = uiState.address,
                    isLiked = uiState.isLiked,
                    likeCount = uiState.likeCount,
                    onLikeClick = { 
                        uiState = uiState.copy(
                            isLiked = !uiState.isLiked,
                            likeCount = if (!uiState.isLiked) uiState.likeCount + 1 else uiState.likeCount - 1
                        )
                    }
                )

                // 탭 바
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
                                uiState = uiState.copy(selectedTab = tab)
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
                        val menuItemsToShow = if (uiState.showAllMenus) {
                            uiState.menuItems
                        } else {
                            uiState.menuItems.take(uiState.maxMenuItemsToShow)
                        }
                        val shouldShowMoreButton = uiState.menuItems.size > uiState.maxMenuItemsToShow && !uiState.showAllMenus

                        SectionCard(
                            title = "메뉴",
                            showMoreButton = shouldShowMoreButton,
                            onShowMoreClick = {
                                uiState = uiState.copy(showAllMenus = !uiState.showAllMenus)
                            },
                            content = {
                                Column {
                                    menuItemsToShow.forEach { menuItem ->
                                        MenuItemRow(
                                            menuName = menuItem.name,
                                            price = menuItem.price
                                        )
                                    }
                                }
                            }
                        )
                    }

                    // 리뷰 섹션
                    item {
                        val reviewsToShow = if (uiState.showAllReviews) {
                            uiState.reviews
                        } else {
                            uiState.reviews.take(uiState.maxReviewsToShow)
                        }
                        val shouldShowMoreButton = uiState.reviews.size > uiState.maxReviewsToShow && !uiState.showAllReviews

                        SectionCard(
                            title = "리뷰 ${uiState.reviewCount}",
                            showMoreButton = shouldShowMoreButton,
                            onShowMoreClick = {
                                uiState = uiState.copy(showAllReviews = !uiState.showAllReviews)
                            },
                            content = {
                                Column {
                                    reviewsToShow.forEach { review ->
                                        ReviewItemRow(
                                            userName = review.userName,
                                            rating = review.rating,
                                            content = review.content,
                                            date = review.date,
                                            images = review.images
                                        )
                                    }
                                }
                            }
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
                contentScale = ContentScale.Fit,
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
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isLiked) "좋아요 취소" else "좋아요",
                    tint = if (isLiked) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onLikeClick() }
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = likeCount.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
@Composable
fun ReviewItemRow(
    userName: String,
    rating: Float,
    content: String,
    date: String,
    images: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    var selectedImageIndex by remember { mutableStateOf<Int?>(null) }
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
                Text(
                    text = userName.take(1),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Image(
                        painter = painterResource(id = R.drawable.verify),
                        contentDescription = "인증 뱃지",
                        modifier = Modifier.size(24.dp)
                    )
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
                            .clickable { selectedImageIndex = index }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "리뷰 이미지",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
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
    }
    
    // 이미지 확대 보기 Dialog
    selectedImageIndex?.let { index ->
        ImageViewerDialog(
            images = images,
            initialIndex = index,
            onDismiss = { selectedImageIndex = null }
        )
    }
}

/**
 * 이미지 확대 보기 Dialog
 */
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
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "확대된 리뷰 이미지 ${currentIndex + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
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

@Preview(showBackground = true)
@Composable
fun PlaceDetailScreenPreview() {
    SulrailTheme {
        placeDetailScreenTest()
    }
}