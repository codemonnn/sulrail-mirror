package com.codemon.sulrail.presentation.ui.screen.place

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.map.TravelMapComponent
import com.codemon.sulrail.presentation.ui.component.map.MapState
import com.codemon.sulrail.presentation.ui.component.map.TravelMarker
import com.codemon.sulrail.presentation.ui.component.map.TravelRoute
import com.codemon.sulrail.presentation.ui.component.map.MarkerType
import com.codemon.sulrail.presentation.ui.component.ListFilter
import com.codemon.sulrail.presentation.ui.component.PlaceCard
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.CameraUpdateFactory

@Composable
fun PlaceSearchScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToPlaceDetail: (String) -> Unit = {},
    onNavigateToPersonalPlace: (Long, String) -> Unit = { _, _ -> },
    onPlaceSelected: (Place) -> Unit = {},
    viewModel: PlaceSearchViewModel = hiltViewModel(),
    mapState: MapState? = null,
    markers: List<TravelMarker> = emptyList(),
    routes: List<TravelRoute> = emptyList(),
    scheduleId: Long = 0L,
    currentDate: String = "",
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cameraPositionState = rememberCameraPositionState()

    // 지도 데이터가 전달되면 ViewModel에 설정
    LaunchedEffect(mapState, markers, routes) {
        if (mapState != null || markers.isNotEmpty() || routes.isNotEmpty()) {
            viewModel.setMapData(mapState, markers, routes)
        }
    }

    PlaceSearchContent(
        uiState = uiState,
        onSearchTextChange = viewModel::updateSearchText,
        onSearchClick = viewModel::searchPlaces,
        onBackClick = {
            viewModel.clearSearch()
            onNavigateBack()
        },
        onClearError = viewModel::clearError,
        onTabSelected = viewModel::selectCategory,
        onPlaceClick = onNavigateToPlaceDetail,
        onPlaceSelected = onPlaceSelected,
        onNavigateToPersonalPlace = { onNavigateToPersonalPlace(scheduleId, currentDate) },
        onMapStateChange = viewModel::updateMapState,
        onFocusedPlaceChange = viewModel::setFocusedPlace,
        onLoadMore = viewModel::loadMorePlaces,
        cameraPositionState = cameraPositionState,
        modifier = modifier
    )
}

@Composable
fun PlaceSearchBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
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
    onTabSelected: (PlaceCategory) -> Unit,
    onPlaceClick: (String) -> Unit,
    onPlaceSelected: (Place) -> Unit,
    onNavigateToPersonalPlace: () -> Unit,
    onMapStateChange: (MapState) -> Unit,
    onFocusedPlaceChange: (Int) -> Unit,
    onLoadMore: () -> Unit,
    cameraPositionState: com.google.maps.android.compose.CameraPositionState,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    // 포커스된 장소가 변경될 때 지도 카메라 이동
    LaunchedEffect(uiState.focusedPlaceIndex) {
        if (uiState.places.isNotEmpty() && uiState.focusedPlaceIndex < uiState.places.size) {
            val focusedPlace = uiState.places[uiState.focusedPlaceIndex]
            focusedPlace.position?.let { position ->
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(position, 15f),
                    1000
                )
            }
        }
    }
    
    // 필터링된 장소 목록
    val filteredPlacesForScroll = remember(uiState.places, uiState.selectedCategory) {
        if (uiState.selectedCategory == PlaceCategory.ALL) {
            uiState.places
        } else {
            uiState.places.filter { place ->
                place.category == uiState.selectedCategory
            }
        }
    }
    
    // 스크롤 위치 감지하여 포커스 변경 - 필터링된 목록 기준
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, filteredPlacesForScroll.size) {
        if (filteredPlacesForScroll.isNotEmpty()) {
            val layoutInfo = listState.layoutInfo
            val totalItemsCount = filteredPlacesForScroll.size
            val firstVisibleIndex = listState.firstVisibleItemIndex
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: firstVisibleIndex

            // 스크롤이 끝까지 내려갔는지 확인
            val isScrolledToEnd = lastVisibleIndex >= totalItemsCount - 1

            val targetFocusIndex = if (isScrolledToEnd) {
                // 스크롤 끝: 마지막 아이템 포커스
                totalItemsCount - 1
            } else {
                // 일반적인 경우: 첫 번째 보이는 아이템 포커스
                firstVisibleIndex.coerceIn(0, totalItemsCount - 1)
            }

            // 필터된 리스트의 인덱스를 원본 리스트의 인덱스로 변환
            if (targetFocusIndex < filteredPlacesForScroll.size) {
                val targetPlace = filteredPlacesForScroll[targetFocusIndex]
                val originalTargetIndex = uiState.places.indexOf(targetPlace)
                val currentFocusIndex = uiState.focusedPlaceIndex

                // 순차적 포커스 변경 (중간 건너뛰기 방지)
                when {
                    originalTargetIndex > currentFocusIndex -> {
                        // 아래로 스크롤: 하나씩 증가
                        val nextIndex = (currentFocusIndex + 1).coerceAtMost(originalTargetIndex)
                        if (nextIndex != currentFocusIndex) {
                            onFocusedPlaceChange(nextIndex)
                        }
                    }
                    originalTargetIndex < currentFocusIndex -> {
                        // 위로 스크롤: 하나씩 감소
                        val nextIndex = (currentFocusIndex - 1).coerceAtLeast(originalTargetIndex)
                        if (nextIndex != currentFocusIndex) {
                            onFocusedPlaceChange(nextIndex)
                        }
                    }
                    // originalTargetIndex == currentFocusIndex인 경우는 변경하지 않음
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // 검색바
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
                placeholder = stringResource(R.string.search_placeholder),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        )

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
            
            // 필터링된 장소 데이터를 마커로 변환
            val filteredPlacesForMap = remember(uiState.places, uiState.selectedCategory) {
                if (uiState.selectedCategory == PlaceCategory.ALL) {
                    uiState.places
                } else {
                    uiState.places.filter { place ->
                        place.category == uiState.selectedCategory
                    }
                }
            }
            
            val placeMarkers = filteredPlacesForMap
                .filter { place -> place.position != null }
                .mapIndexed { index, place ->
                    val originalIndex = uiState.places.indexOf(place)
                    TravelMarker(
                        id = place.id,
                        position = place.position!!,
                        title = place.name,
                        subtitle = place.address,
                        type = when (place.category) {
                            PlaceCategory.RESTAURANT -> MarkerType.RESTAURANT
                            PlaceCategory.ATTRACTION -> MarkerType.ATTRACTION
                            PlaceCategory.ACCOMMODATION -> MarkerType.HOTEL
                            else -> MarkerType.CUSTOM
                        },
                        number = index + 1,
                        isSelected = originalIndex == uiState.focusedPlaceIndex,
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

        // 카테고리 탭
        ListFilter(
            items = listOf(PlaceCategory.RESTAURANT, PlaceCategory.ATTRACTION, PlaceCategory.ACCOMMODATION),
            selectedItem = if (uiState.selectedCategory == PlaceCategory.ALL) null else uiState.selectedCategory,
            onItemSelected = { category ->
                onTabSelected(category ?: PlaceCategory.ALL)
            },
            itemToString = { category ->
                when (category) {
                    PlaceCategory.RESTAURANT -> "음식점"
                    PlaceCategory.ATTRACTION -> "명소"
                    PlaceCategory.ACCOMMODATION -> "숙소"
                    PlaceCategory.ALL -> "전체"
                }
            },
            modifier = Modifier.padding(16.dp),
            allItemLabel = "전체"
        )

        // AI 추천 장소 텍스트
        Text(
            text = "AI 추천 장소",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // 장소 목록 (필터링 적용)
        val filteredPlaces = remember(uiState.places, uiState.selectedCategory) {
            if (uiState.selectedCategory == PlaceCategory.ALL) {
                uiState.places
            } else {
                uiState.places.filter { place ->
                    place.category == uiState.selectedCategory
                }
            }
        }
        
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
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPlaces.size) { index ->
                    val place = filteredPlaces[index]
                    val originalIndex = uiState.places.indexOf(place)
                    
                    PlaceCard(
                        imageUrl = place.imageUrl,
                        name = place.name,
                        address = place.address,
                        category = place.category,
                        tags = place.tags,
                        rating = place.rating,
                        reviewCount = place.reviewCount,
                        distance = place.distance,
                        position = place.position,
                        isFocused = originalIndex == uiState.focusedPlaceIndex,
                        onCardClick = { 
                            onFocusedPlaceChange(originalIndex)
                            onPlaceClick(place.id) 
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
            onTabSelected = {},
            onPlaceClick = {},
            onPlaceSelected = {},
            onNavigateToPersonalPlace = {},
            onMapStateChange = {},
            onFocusedPlaceChange = {},
            onLoadMore = {},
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