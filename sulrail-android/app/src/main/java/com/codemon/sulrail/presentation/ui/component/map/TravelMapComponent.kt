package com.codemon.sulrail.presentation.ui.component.map

import android.content.Context
import android.content.res.Resources.Theme
import android.graphics.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.ui.component.ListFilter
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

enum class MarkerType {
    ATTRACTION,
    RESTAURANT,
    TRAIN,
    HOTEL,
    CUSTOM
}

data class TravelMarker(
    val id: String,
    val position: LatLng,
    val title: String,
    val subtitle: String? = null,
    val type: MarkerType,
    val number: Int? = null,
    val isSelected: Boolean = false,
    val isPlaceMarker: Boolean = false
)

data class TravelRoute(
    val id: String,
    val points: List<LatLng>,
    val color: Color = primaryLight,
    val isDashed: Boolean = false,
    val width: Float = 5f
)

data class MapState(
    val showMarkers: Boolean = true,
    val showRoutes: Boolean = true,
    val selectedMarkerId: String? = null,
    val markerTypeFilter: MarkerType? = null,
    val cameraPosition: CameraPosition
)

@Composable
fun TravelMapComponent(
    modifier: Modifier = Modifier,
    markers: List<TravelMarker> = emptyList(),
    routes: List<TravelRoute> = emptyList(),
    initialCameraPosition: CameraPosition = CameraPosition.fromLatLngZoom(
        LatLng(35.1796, 129.0756), // 기본 좌표
        10f
    ),
    mapState: MapState = MapState(cameraPosition = initialCameraPosition),
    cameraPositionState: CameraPositionState = rememberCameraPositionState(),
    shouldMaintainZoom: Boolean = false,
    onMarkerClick: (TravelMarker) -> Unit = {},
    onMapClick: (LatLng) -> Unit = {},
    onMapStateChange: (MapState) -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val density = LocalDensity.current

    // 자동 지도 범위 조정 (zoom 유지 모드가 아닐 때만)
    LaunchedEffect(markers, shouldMaintainZoom) {
        if (markers.isNotEmpty() && !shouldMaintainZoom) {
            kotlinx.coroutines.delay(500)
            MapUtils.fitBounds(cameraPositionState, markers, padding = 150)
        }
    }

    // 선택된 마커가 변경될 때 해당 위치로 이동 (zoom 유지 모드가 아닐 때만)
    LaunchedEffect(mapState.selectedMarkerId, shouldMaintainZoom) {
        if (!shouldMaintainZoom) {
            mapState.selectedMarkerId?.let { selectedId ->
                val selectedMarker = markers.find { it.id == selectedId }
                selectedMarker?.let { marker ->
                    MapUtils.moveToLocation(
                        cameraPositionState,
                        marker.position,
                        zoom = 16f
                    )
                }
            }
        }
    }

    Box(modifier = modifier) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapClick = onMapClick,
            properties = MapProperties(
                mapType = MapType.NORMAL,
                isMyLocationEnabled = false
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                mapToolbarEnabled = false
            )
        ) {
            // 경로 표시
            if (mapState.showRoutes) {
                routes.forEach { route ->
                    Polyline(
                        points = route.points,
                        color = route.color,
                        width = route.width,
                        pattern = if (route.isDashed) {
                            listOf(
                                Dash(30f),
                                Gap(10f)
                            )
                        } else null
                    )
                }
            }

            // 마커 표시 - 커스텀 번호 마커 사용
            if (mapState.showMarkers) {
                val filteredMarkers = if (mapState.markerTypeFilter != null) {
                    markers.filter { it.type == mapState.markerTypeFilter }
                } else {
                    markers
                }

                filteredMarkers.forEach { marker ->
                    val isSelected = marker.isSelected || mapState.selectedMarkerId == marker.id
                    
                    Marker(
                        state = MarkerState(position = marker.position),
                        title = marker.title,
                        snippet = marker.subtitle,
                        icon = if (marker.isPlaceMarker) {
                            createAnimatedPlaceMarker(
                                context = context,
                                marker = marker,
                                isSelected = isSelected,
                                density = density.density
                            )
                        } else {
                            createCustomNumberedMarker(
                                context = context,
                                marker = marker,
                                isSelected = isSelected,
                                density = density.density
                            )
                        },
                        onClick = {
                            onMarkerClick(marker)
                            if (!shouldMaintainZoom) {
                                coroutineScope.launch {
                                    MapUtils.moveToLocation(
                                        cameraPositionState,
                                        marker.position,
                                        zoom = 16f
                                    )
                                }
                            }
                            true
                        }
                    )
                    
                }
            }
        }

        // 지도 컨트롤 UI
        EnhancedMapControlsOverlay(
            modifier = Modifier.align(Alignment.TopEnd),
            onZoomIn = {
                cameraPositionState.move(CameraUpdateFactory.zoomIn())
            },
            onZoomOut = {
                cameraPositionState.move(CameraUpdateFactory.zoomOut())
            },
            onFitBounds = {
                coroutineScope.launch {
                    if (markers.isNotEmpty()) {
                        MapUtils.fitBounds(cameraPositionState, markers, padding = 150)
                    }
                }
            }
        )

        // 필터 컨트롤 UI
//        ListFilter(
//            items = listOf(MarkerType.ATTRACTION, MarkerType.RESTAURANT),
//            selectedItem = mapState.markerTypeFilter,
//            onItemSelected = { filter ->
//                onMapStateChange(mapState.copy(markerTypeFilter = filter))
//                coroutineScope.launch {
//                    val filteredMarkers = if (filter != null) {
//                        markers.filter { it.type == filter }
//                    } else {
//                        markers
//                    }
//                    if (filteredMarkers.isNotEmpty()) {
//                        MapUtils.fitBounds(cameraPositionState, filteredMarkers, padding = 150)
//                    }
//                }
//            },
//            itemToString = { markerType ->
//                when (markerType) {
//                    MarkerType.ATTRACTION -> stringResource(R.string.sights)
//                    MarkerType.RESTAURANT -> stringResource(R.string.restaurant)
//                    MarkerType.TRAIN -> "기차"
//                    MarkerType.HOTEL -> "호텔"
//                    MarkerType.CUSTOM -> "기타"
//                }
//            },
//            modifier = Modifier
//                .align(Alignment.TopStart)
//                .padding(16.dp),
//            allItemLabel = stringResource(R.string.all),
//            selectedContainerColor = MaterialTheme.colorScheme.primary,
//            selectedLabelColor = Color.White,
//            containerColor = Color.White
//        )
    }
}

/**
 * 장소 마커 생성 함수 (번호 없는 도트 스타일)
 */
private fun createCustomPlaceMarker(
    context: Context,
    marker: TravelMarker,
    isSelected: Boolean,
    density: Float
): BitmapDescriptor {
    // 마커 크기 설정 (더 작게)
    val size = if (isSelected) (40 * density).toInt() else (32 * density).toInt()

    // 마커 타입별 색상 설정
    val backgroundColor = when (marker.type) {
        MarkerType.ATTRACTION -> android.graphics.Color.parseColor("#45CEDB")
        MarkerType.RESTAURANT -> android.graphics.Color.parseColor("#FF6B6B")
        MarkerType.TRAIN -> android.graphics.Color.parseColor("#4ECDC4")
        MarkerType.HOTEL -> android.graphics.Color.parseColor("#9B59B6")
        MarkerType.CUSTOM -> android.graphics.Color.parseColor("#808080")
    }

    // 선택된 마커는 더 밝은 색상
    val finalBackgroundColor = if (isSelected) {
        adjustColorBrightness(backgroundColor, 1.3f)
    } else {
        backgroundColor
    }

    // 비트맵 생성
    val bitmap = Bitmap.createBitmap(size, size + (6 * density).toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // 마커 그리기
    val paint = Paint().apply {
        isAntiAlias = true
    }

    // 그림자 그리기
    paint.color = android.graphics.Color.argb(60, 0, 0, 0)
    canvas.drawCircle(
        size / 2f,
        size / 2f + (2 * density),
        (size / 2f) - (1 * density),
        paint
    )

    // 외곽선 그리기 (더 두껍게)
    paint.color = android.graphics.Color.WHITE
    paint.strokeWidth = 4 * density
    paint.style = Paint.Style.FILL
    canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (1 * density), paint)

    // 배경 원 그리기 (더 작게)
    paint.color = finalBackgroundColor
    canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (3 * density), paint)

    // 중앙에 작은 흰색 점 추가
    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(size / 2f, size / 2f, 3 * density, paint)

    // 선택된 마커에는 강조 링 추가 (더 두껍게)
    if (isSelected) {
        paint.color = android.graphics.Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 6 * density
        canvas.drawCircle(size / 2f, size / 2f, (size / 2f) + (2 * density), paint)
        
        // 추가 내부 링
        paint.strokeWidth = 2 * density
        canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (1 * density), paint)
    }

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

/**
 커스텀 번호 마커 생성 함수
 */
private fun createCustomNumberedMarker(
    context: Context,
    marker: TravelMarker,
    isSelected: Boolean,
    density: Float
): BitmapDescriptor {
    // 마커 크기 설정
    val size = if (isSelected) (60 * density).toInt() else (50 * density).toInt()
    val textSize = if (isSelected) (18 * density) else (16 * density)

    // 마커 타입별 색상 설정
    val backgroundColor = when (marker.type) {
        MarkerType.ATTRACTION -> android.graphics.Color.parseColor("#45CEDB")
        MarkerType.RESTAURANT -> android.graphics.Color.parseColor("#FF6B6B")
        MarkerType.TRAIN -> android.graphics.Color.parseColor("#4ECDC4")
        MarkerType.HOTEL -> android.graphics.Color.parseColor("#9B59B6")
        MarkerType.CUSTOM -> android.graphics.Color.parseColor("#808080")
    }

    // 선택된 마커는 더 밝은 색상
    val finalBackgroundColor = if (isSelected) {
        adjustColorBrightness(backgroundColor, 1.3f)
    } else {
        backgroundColor
    }

    // 비트맵 생성
    val bitmap = Bitmap.createBitmap(size, size + (10 * density).toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // 마커 그리기
    val paint = Paint().apply {
        isAntiAlias = true
    }

    // 그림자 그리기
    paint.color = android.graphics.Color.argb(100, 0, 0, 0)
    canvas.drawCircle(
        size / 2f,
        size / 2f + (3 * density),
        (size / 2f) - (2 * density),
        paint
    )

    // 외곽선 그리기
    paint.color = android.graphics.Color.WHITE
    paint.strokeWidth = 3 * density
    paint.style = Paint.Style.FILL
    canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (2 * density), paint)

    // 배경 원 그리기
    paint.color = finalBackgroundColor
    canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (4 * density), paint)

    // 텍스트 그리기
    val textPaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        this.textSize = textSize
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    val text = when (marker.type) {
        MarkerType.TRAIN -> "🚄"
        MarkerType.HOTEL -> "🏨"
        else -> marker.number?.toString() ?: "•"
    }

    // 텍스트 중앙 정렬을 위한 계산
    val textBounds = Rect()
    textPaint.getTextBounds(text, 0, text.length, textBounds)
    val textHeight = textBounds.height()

    canvas.drawText(
        text,
        size / 2f,
        size / 2f + textHeight / 2f,
        textPaint
    )

    // 선택된 마커에는 강조 링 추가
    if (isSelected) {
        paint.color = android.graphics.Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4 * density
        canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (1 * density), paint)
    }

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

// 색상 밝기 조정 함수
private fun adjustColorBrightness(color: Int, factor: Float): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color, hsv)
    hsv[2] = Math.min(hsv[2] * factor, 1.0f)
    return android.graphics.Color.HSVToColor(hsv)
}

// 개선된 지도 컨트롤
@Composable
private fun EnhancedMapControlsOverlay(
    modifier: Modifier = Modifier,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onFitBounds: () -> Unit
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // 모든 마커 보기 버튼
        Card(
            modifier = Modifier.size(40.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            IconButton(
                onClick = onFitBounds,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "⌂",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // 줌 인 버튼
        Card(
            modifier = Modifier.size(40.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            IconButton(
                onClick = onZoomIn,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        // 줌 아웃 버튼
        Card(
            modifier = Modifier.size(40.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            IconButton(
                onClick = onZoomOut,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "−",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}

/**
 * 애니메이션이 적용된 장소 마커 생성 함수
 */
private fun createAnimatedPlaceMarker(
    context: Context,
    marker: TravelMarker,
    isSelected: Boolean,
    density: Float
): BitmapDescriptor {
    // 기본 마커 크기 설정 (선택된 마커는 더 크게)
    val baseSize = if (isSelected) (50 * density).toInt() else (32 * density).toInt()
    
    // 마커 타입별 색상 설정
    val backgroundColor = when (marker.type) {
        MarkerType.ATTRACTION -> android.graphics.Color.parseColor("#45CEDB")
        MarkerType.RESTAURANT -> android.graphics.Color.parseColor("#FF6B6B")
        MarkerType.TRAIN -> android.graphics.Color.parseColor("#4ECDC4")
        MarkerType.HOTEL -> android.graphics.Color.parseColor("#9B59B6")
        MarkerType.CUSTOM -> android.graphics.Color.parseColor("#808080")
    }

    // 선택된 마커는 더 강한 색상과 특별한 효과
    val finalBackgroundColor = if (isSelected) {
        android.graphics.Color.parseColor("#FF4444") // 강한 빨간색으로 변경
    } else {
        backgroundColor
    }

    // 비트맵 생성 (선택된 마커는 더 큰 캔버스 사용)
    val canvasSize = if (isSelected) (baseSize * 1.5f).toInt() else baseSize
    val bitmap = Bitmap.createBitmap(canvasSize, canvasSize + (8 * density).toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint().apply {
        isAntiAlias = true
    }

    val centerX = canvasSize / 2f
    val centerY = canvasSize / 2f

    // 선택된 마커에만 펄스 링 추가
    if (isSelected) {
        // 외부 펄스 링 (반투명)
        paint.color = android.graphics.Color.argb(80, 255, 68, 68)
        canvas.drawCircle(centerX, centerY, baseSize / 2f + (8 * density), paint)
        
        // 중간 펄스 링
        paint.color = android.graphics.Color.argb(120, 255, 68, 68)
        canvas.drawCircle(centerX, centerY, baseSize / 2f + (4 * density), paint)
    }

    // 그림자 그리기
    paint.color = android.graphics.Color.argb(100, 0, 0, 0)
    canvas.drawCircle(centerX, centerY + (2 * density), (baseSize / 2f) - (1 * density), paint)

    // 외곽선 그리기
    paint.color = android.graphics.Color.WHITE
    paint.strokeWidth = if (isSelected) 6 * density else 4 * density
    paint.style = Paint.Style.FILL
    canvas.drawCircle(centerX, centerY, (baseSize / 2f) - (1 * density), paint)

    // 배경 원 그리기
    paint.color = finalBackgroundColor
    canvas.drawCircle(centerX, centerY, (baseSize / 2f) - (if (isSelected) 4 * density else 3 * density), paint)

    // 중앙에 작은 흰색 점 추가
    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(centerX, centerY, if (isSelected) 4 * density else 3 * density, paint)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}


