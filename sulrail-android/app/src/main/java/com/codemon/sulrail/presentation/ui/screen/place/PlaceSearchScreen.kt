package com.codemon.sulrail.presentation.ui.screen.place

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.domain.entity.place.PlaceCategoryType
import com.codemon.sulrail.domain.entity.place.PlaceCardDetail
import com.codemon.sulrail.presentation.ui.component.map.TravelMapComponent
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.presentation.ui.component.map.MarkerType
import com.codemon.sulrail.presentation.ui.component.PlaceCard
import com.codemon.sulrail.presentation.ui.component.CategoryFilterTabs
import com.codemon.sulrail.presentation.ui.component.RegionBoxWithBottomSheet
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.CameraUpdateFactory
import kotlinx.coroutines.launch

@Composable
fun PlaceSearchScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToPlaceDetail: (String) -> Unit = {},
    onNavigateToPersonalPlace: (Long, String) -> Unit = { _, _ -> },
    onPlaceSelected: (PlaceCardDetail) -> Unit = {},
    viewModel: PlaceSearchViewModel = hiltViewModel(),
    mapState: MapState? = null,
    markers: List<TravelMarker> = emptyList(),
    routes: List<TravelRoute> = emptyList(),
    scheduleId: Long = 0L,
    currentDate: String = "",
    isAiRecommendMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cameraPositionState = rememberCameraPositionState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // 지도 데이터가 전달되면 ViewModel에 설정
    LaunchedEffect(mapState, markers, routes) {
        if (mapState != null || markers.isNotEmpty() || routes.isNotEmpty()) {
            viewModel.setMapData(mapState, markers, routes)
        }
    }
    
    // AI 추천 모드 설정 및 데이터 로드
    LaunchedEffect(isAiRecommendMode) {
        android.util.Log.d("PlaceSearchScreen", "LaunchedEffect: isAiRecommendMode=$isAiRecommendMode, scheduleId=$scheduleId, currentDate=$currentDate")
        viewModel.setAiRecommendMode(isAiRecommendMode)
        if (isAiRecommendMode && scheduleId > 0 && currentDate.isNotEmpty()) {
            try {
                val date = java.time.LocalDate.parse(currentDate)
                android.util.Log.d("PlaceSearchScreen", "Calling loadAiRecommendPlaces with scheduleId=$scheduleId, date=$date")
                viewModel.loadAiRecommendPlaces(scheduleId, date)
            } catch (e: Exception) {
                android.util.Log.e("PlaceSearchScreen", "Failed to parse date: $currentDate", e)
            }
        } else {
            android.util.Log.d("PlaceSearchScreen", "Not loading AI recommendations: isAiMode=$isAiRecommendMode, scheduleId=$scheduleId, currentDate='$currentDate'")
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    PlaceFilterDrawer(
                        uiState = uiState,
                        onRegionSelected = viewModel::selectRegion,
                        onClearRegionFilter = viewModel::clearRegionFilter,
                        onCloseDrawer = {
                            coroutineScope.launch {
                                drawerState.close()
                            }
                        }
                    )
                }
            },
            gesturesEnabled = false,
            modifier = modifier.fillMaxSize()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                PlaceSearchContent(
        uiState = uiState,
        onSearchTextChange = viewModel::updateSearchText,
        onSearchClick = viewModel::searchPlaces,
        onBackClick = {
            viewModel.clearSearch()
            onNavigateBack()
        },
        onClearError = viewModel::clearError,
        onCategorySelected = viewModel::selectCategory,
        onAiCategorySelected = viewModel::selectAiCategory,
        onPlaceClick = onNavigateToPlaceDetail,
        onPlaceSelected = onPlaceSelected,
        onNavigateToPersonalPlace = { onNavigateToPersonalPlace(scheduleId, currentDate) },
        onMapStateChange = viewModel::updateMapState,
        onFocusedPlaceChange = viewModel::setFocusedPlace,
        onLoadMore = viewModel::loadMorePlaces,
        onFilterClick = {
            coroutineScope.launch { drawerState.open() }
        },
        cameraPositionState = cameraPositionState,
        modifier = Modifier.fillMaxSize()
    )
            }
        }
    }
}

@Composable
fun PlaceSearchBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit = {},
    placeholder: String = stringResource(R.string.search_placeholder),
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(
                color = MaterialTheme.colorScheme.surface,
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_back_fill),
                contentDescription = stringResource(R.string.action_back),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .clickable {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
        ) {
            BasicTextField(
                value = searchText,
                onValueChange = onSearchTextChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onSearchClick()
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
            
            if (searchText.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
        
        IconButton(
            onClick = onFilterClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_filter_fill),
                contentDescription = "필터",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        
        IconButton(
            onClick = {
                onSearchClick()
                keyboardController?.hide()
                focusManager.clearFocus()
            },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_search_fill),
                contentDescription = stringResource(R.string.search),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
internal fun PlaceSearchContent(
    uiState: PlaceSearchUiState,
    onSearchTextChange: (String) -> Unit,
    onSearchClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onClearError: () -> Unit,
    onCategorySelected: (PlaceCategoryType) -> Unit,
    onAiCategorySelected: (String) -> Unit,
    onPlaceClick: (String) -> Unit,
    onPlaceSelected: (PlaceCardDetail) -> Unit,
    onNavigateToPersonalPlace: () -> Unit,
    onMapStateChange: (MapState) -> Unit,
    onFocusedPlaceChange: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onFilterClick: () -> Unit = {},
    cameraPositionState: com.google.maps.android.compose.CameraPositionState,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    // 필터링된 장소 목록 (서버에서 이미 필터링되어 옴)
    val filteredPlacesForScroll = remember(uiState.places) {
        uiState.places
    }

    // 포커스된 장소가 변경될 때 지도 카메라 이동
    LaunchedEffect(uiState.focusedPlaceIndex) {
        if (uiState.places.isNotEmpty() && uiState.focusedPlaceIndex < uiState.places.size) {
            val focusedPlace = uiState.places[uiState.focusedPlaceIndex]
            focusedPlace.position?.let { position ->
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(position, 14f),
                    1000
                )
            }
        }
    }
    
    // 스크롤 위치 감지하여 포커스 변경 - 가운데 보이는 카드에 포커스
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, filteredPlacesForScroll.size) {
        if (filteredPlacesForScroll.isNotEmpty()) {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            
            if (visibleItems.isNotEmpty()) {
                // 화면 중앙 위치 계산
                val containerCenter = layoutInfo.viewportSize.height / 2
                
                // 중앙에 가장 가까운 아이템 찾기
                val centerItem = visibleItems.minByOrNull { item ->
                    val itemCenter = item.offset + (item.size / 2)
                    kotlin.math.abs(itemCenter - containerCenter)
                }
                
                if (centerItem != null) {
                    val targetFocusIndex = centerItem.index.coerceIn(0, filteredPlacesForScroll.size - 1)
                    
                    // 필터된 리스트의 인덱스를 원본 리스트의 인덱스로 변환
                    if (targetFocusIndex < filteredPlacesForScroll.size) {
                        val targetPlace = filteredPlacesForScroll[targetFocusIndex]
                        val originalTargetIndex = uiState.places.indexOf(targetPlace)
                        
                        if (originalTargetIndex != -1 && originalTargetIndex != uiState.focusedPlaceIndex) {
                            onFocusedPlaceChange(originalTargetIndex)
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // 검색바 (AI 추천 모드가 아닐 때만 표시)
        if (!uiState.isAiRecommendMode) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                PlaceSearchBar(
                    searchText = uiState.searchText,
                    onSearchTextChange = onSearchTextChange,
                    onBackClick = onBackClick,
                    onSearchClick = { onSearchClick(uiState.searchText) },
                    onFilterClick = onFilterClick,
                    placeholder = stringResource(R.string.search_placeholder),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        } else {
            // AI 추천 모드일 때 간단한 헤더
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_back_fill),
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Text(
                        text = "AI 추천 장소",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        }

        // 지도 섹션
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val displayMapState = uiState.mapState ?: MapState(
                cameraPosition = CameraPosition.fromLatLngZoom(
                    LatLng(35.1595, 129.1600), // 부산 해운대 기본 위치
                    10f
                )
            )
            
            // 장소 데이터를 마커로 변환 (서버에서 이미 필터링됨)
            val placeMarkers = uiState.places
                .mapIndexed { index, place ->
                    TravelMarker(
                        id = place.placeDetail.placeId,
                        position = place.position,
                        title = place.placeDetail.name,
                        subtitle = place.displayAddress,
                        type = when (place.categoryType) {
                            PlaceCategoryType.RESTAURANT -> MarkerType.RESTAURANT
                            PlaceCategoryType.ATTRACTION -> MarkerType.ATTRACTION
                            PlaceCategoryType.ACCOMMODATION -> MarkerType.ACCOMMODATION
                            else -> MarkerType.CUSTOM
                        },
                        number = index + 1,
                        isSelected = index == uiState.focusedPlaceIndex,
                        isPlaceMarker = true
                    )
                }
            
            // 기존 마커와 장소 마커를 합침
            val allMarkers = uiState.markers + placeMarkers
            
            TravelMapComponent(
                modifier = Modifier.fillMaxSize(),
                markers = allMarkers,
                routes = uiState.routes,
                mapState = displayMapState,
                cameraPositionState = cameraPositionState,
                shouldMaintainZoom = true,
                onMarkerClick = { marker ->
                    // 마커 클릭 시 해당 장소로 카메라 이동
                },
                onMapClick = { latLng ->
                    // 지도 클릭 처리
                },
                onMapStateChange = onMapStateChange
            )
        }

        // 카테고리 필터 탭
        if (uiState.isAiRecommendMode) {
            // AI 추천 모드에서는 AI 카테고리 사용
            if (uiState.availableAiCategories.isNotEmpty()) {
                AiCategoryFilterTabs(
                    availableCategories = uiState.availableAiCategories,
                    selectedCategory = uiState.selectedAiCategory,
                    onCategorySelected = onAiCategorySelected,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            // 일반 모드에서는 기존 카테고리 사용
            if (uiState.availableCategories.isNotEmpty()) {
                CategoryFilterTabs(
                    availableCategories = uiState.availableCategories,
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = onCategorySelected,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 장소 목록 (서버에서 이미 필터링되어 옴)
        val filteredPlaces = uiState.places
        
        if (uiState.isLoading) {
            // 로딩 중일 때 로딩 인디케이터 표시
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (filteredPlaces.isEmpty() && uiState.hasSearched && !uiState.isSearching) {
            // 검색을 실행했지만 결과가 없을 때 EmptyPlaceSearchContent 표시
            EmptyPlaceSearchContent(
                onSuggestLocation = onNavigateToPersonalPlace,
                modifier = Modifier.fillMaxSize()
            )
        } else if (filteredPlaces.isNotEmpty()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPlaces.size) { index ->
                    val place = filteredPlaces[index]
                    val originalIndex = uiState.places.indexOf(place)
                    
                    PlaceCard(
                        imageUrl = place.placeDetail.image,
                        name = place.placeDetail.name,
                        address = place.displayAddress,
                        category = place.categoryType,
                        tags = place.tags,
                        rating = null,
                        reviewCount = 0,
                        distance = null,
                        position = place.position,
                        isFocused = originalIndex == uiState.focusedPlaceIndex,
                        onCardClick = { 
                            onFocusedPlaceChange(originalIndex)
                            onPlaceClick(place.placeDetail.placeId.toString()) 
                        },
                        onSelectClick = { 
                            onPlaceSelected(place)
                        }
                    )
                    
                    if (index == filteredPlaces.size - 1 && uiState.hasMore && !uiState.isLoadingMore) {
                        LaunchedEffect(index) {
                            onLoadMore()
                        }
                    }
                }
                
                if (uiState.isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        } else {
            // 검색어가 없을 때 기본 메시지 표시
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "검색어를 입력해주세요",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyPlaceSearchContent(
    onSuggestLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            imageVector = ImageVector.vectorResource(R.drawable.ic_search_fill),
            contentDescription = stringResource(R.string.ic_serach),
            modifier = Modifier.size(120.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = stringResource(R.string.no_search_result),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = stringResource(R.string.try_register_place),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onSuggestLocation,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .wrapContentWidth()
                .height(48.dp)
        ) {
            Text(
                text = stringResource(R.string.add_personal_place),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlaceSearchBarPreview() {
    SulrailTheme {
        var searchText by remember { mutableStateOf("") }
        PlaceSearchBar(
            searchText = searchText,
            onSearchTextChange = { searchText = it },
            onBackClick = {},
            onSearchClick = {},
            placeholder = stringResource(R.string.search_placeholder),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PlaceSearchContentPreview() {
    SulrailTheme {
        val cameraPositionState = rememberCameraPositionState()
        PlaceSearchContent(
            uiState = PlaceSearchUiState(searchText = ""),
            onSearchTextChange = {},
            onSearchClick = {},
            onBackClick = {},
            onClearError = {},
            onCategorySelected = {},
            onAiCategorySelected = {},
            onPlaceClick = {},
            onPlaceSelected = {},
            onNavigateToPersonalPlace = {},
            onMapStateChange = {},
            onFocusedPlaceChange = {},
            onLoadMore = {},
            onFilterClick = {},
            cameraPositionState = cameraPositionState
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyPlaceSearchContentPreview() {
    SulrailTheme {
        EmptyPlaceSearchContent(
            onSuggestLocation = {
                // 나만의 장소 추가 버튼 클릭시 동작
            }
        )
    }
}

@Composable
fun PlaceFilterDrawer(
    uiState: PlaceSearchUiState,
    onRegionSelected: (String, String) -> Unit,
    onClearRegionFilter: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(320.dp)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 20.dp, start = 20.dp, end = 20.dp)
        ) {
            // 헤더
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "장소 검색 필터",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                IconButton(onClick = onCloseDrawer) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_back_fill),
                        contentDescription = "닫기",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer(rotationZ = 180f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 여행 지역
            Text(
                text = "여행 지역",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (uiState.isLoadingRegions) {
                Text(
                    text = "지역 정보를 불러오는 중...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // 선택된 지역 표시 (단일 선택) - Chip 형태
                if (uiState.selectedRegionName != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        SelectedRegionChip(
                            text = uiState.selectedRegionName!!,
                            onRemove = onClearRegionFilter
                        )
                    }
                }
                
                // 지역 선택 박스 (BottomSheet 방식) - 단일 선택
                uiState.region?.let { region ->
                    RegionBoxWithBottomSheet(
                        selectedRegions = if (uiState.selectedRegionName != null) listOf(uiState.selectedRegionName!!) else emptyList(),
                        region = region,
                        onRegionSelected = { regionCode, regionName ->
                            onRegionSelected(regionCode, regionName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 적용 버튼
            Button(
                onClick = onCloseDrawer,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "적용",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * X 버튼이 있는 선택된 지역 칩
 */
@Composable
fun SelectedRegionChip(
    text: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "제거",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * AI 추천 카테고리 필터 탭
 */
@Composable
fun AiCategoryFilterTabs(
    availableCategories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(availableCategories) { category ->
            val isSelected = category == selectedCategory
            FilterChip(
                selected = isSelected,
                onClick = { onCategorySelected(category) },
                label = {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            )
        }
    }
}