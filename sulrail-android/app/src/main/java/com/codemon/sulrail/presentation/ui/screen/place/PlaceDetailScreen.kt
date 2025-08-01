package com.codemon.sulrail.presentation.ui.screen.place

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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.place.MenuItemRow
import com.codemon.sulrail.presentation.ui.component.place.PlaceHeaderCard
import com.codemon.sulrail.presentation.ui.component.place.ReviewItemRow
import com.codemon.sulrail.presentation.ui.component.place.SectionCard
import kotlinx.coroutines.launch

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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlaceDetailScreenContent(
    uiState: PlaceDetailUiState,
    onNavigateBack: () -> Unit,
    onLikeClick: () -> Unit,
    onSelectTab: (PlaceDetailTab) -> Unit,
    onToggleShowAllMenus: () -> Unit,
    onToggleShowAllReviews: () -> Unit
) {
    val contentListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 이미지만 스크롤 가능한 영역
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            item {
                // 이미지 영역만
                PlaceImageSection(
                    image = uiState.image,
                )
            }
        }
        
        // 고정 영역: 장소 정보
        PlaceInfoSection(
            placeName = uiState.placeName,
            category = uiState.category,
            address = uiState.address,
            isLiked = uiState.isLiked,
            likeCount = uiState.likeCount,
            onLikeClick = onLikeClick
        )
        
        // 고정 영역: 탭 바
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
                        onSelectTab(tab)
                        // 탭 클릭 시 해당 섹션으로 즉시 스크롤
                        coroutineScope.launch {
                            when (tab) {
                                PlaceDetailTab.PRICE_INFO -> contentListState.scrollToItem(0) // 메뉴 섹션
                                PlaceDetailTab.REVIEWS -> contentListState.scrollToItem(1) // 리뷰 섹션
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
        
        // 탭 컨텐츠 영역 - 스크롤 가능
        LazyColumn(
            state = contentListState,
            modifier = Modifier.weight(2f),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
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
                    onShowMoreClick = onToggleShowAllMenus,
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
                    onShowMoreClick = onToggleShowAllReviews,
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
                    },
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun PlaceImageSection(
    image: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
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
}

@Composable
private fun PlaceInfoSection(
    placeName: String,
    category: String,
    address: String,
    isLiked: Boolean,
    likeCount: Int,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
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
                images = listOf()
            ),
            Review(
                id = "2",
                userName = "민지님",
                rating = 4f,
                content = "가서 어떻게 준 우리집 밑전만 맞지만 떡볶이가 정말 맛있어요. 기계 근처에 집간장 좋고, 어떻게 추천 할 건 같아요.",
                date = "2023년 6월 여행",
                images = listOf()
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
            ) {
                PlaceDetailScreenContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onLikeClick = { 
                        uiState = uiState.copy(
                            isLiked = !uiState.isLiked,
                            likeCount = if (!uiState.isLiked) uiState.likeCount + 1 else uiState.likeCount - 1
                        )
                    },
                    onSelectTab = { tab ->
                        uiState = uiState.copy(selectedTab = tab)
                    },
                    onToggleShowAllMenus = {
                        uiState = uiState.copy(showAllMenus = !uiState.showAllMenus)
                    },
                    onToggleShowAllReviews = {
                        uiState = uiState.copy(showAllReviews = !uiState.showAllReviews)
                    }
                )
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