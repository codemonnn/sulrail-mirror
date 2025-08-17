package com.codemon.sulrail.presentation.ui.component.map

import android.content.Context
import android.graphics.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.presentation.theme.primaryLight
import android.util.Log
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

enum class MarkerType {
    ATTRACTION,     // 명소
    SHOP,          // 가게
    RESTAURANT,    // 음식점
    FESTIVAL,      // 축제
    ACCOMMODATION, // 숙소
    MARKET,        // 시장
    TRAIN,         // 기차 (기존)
    CUSTOM         // 기타 (기존)
}

data class TravelMarker(
    val id: Long,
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
    val selectedMarkerId: Long? = null,
    val markerTypeFilter: MarkerType? = null,
    val cameraPosition: CameraPosition
)

@Composable
fun TravelMapComponent(
    modifier: Modifier = Modifier,
    markers: List<TravelMarker> = emptyList(),
    routes: List<TravelRoute> = emptyList(),
    initialCameraPosition: CameraPosition = CameraPosition.fromLatLngZoom(
        LatLng(36.5, 127.5), // 남한 전체 보기 좌표
        6f // 더 넓은 지역이 보이도록 줄임 레벨 조정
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
    
    // mapState.cameraPosition을 cameraPositionState에 반영
    LaunchedEffect(mapState.cameraPosition) {
        if (mapState.cameraPosition.target.latitude != 0.0 || mapState.cameraPosition.target.longitude != 0.0) {
            try {
                // 기존 애니메이션이 있다면 중지하고 새 위치로 이동
                cameraPositionState.move(
                    update = com.google.android.gms.maps.CameraUpdateFactory.newCameraPosition(mapState.cameraPosition)
                )
            } catch (e: Exception) {
                // 애니메이션 충돌 시 무시하고 계속 진행
                android.util.Log.w("TravelMapComponent", "Camera animation conflict ignored", e)
            }
        }
    }

    // 자동 지도 범위 조정 (zoom 유지 모드가 아닐 때만)
    LaunchedEffect(markers, shouldMaintainZoom) {
        if (markers.isNotEmpty() && !shouldMaintainZoom) {
            kotlinx.coroutines.delay(800) // 지도 초기화 시간을 좀 더 줌
            try {
                MapUtils.fitBounds(cameraPositionState, markers, padding = 80) // 패딩 값 감소
            } catch (e: Exception) {
                // 오류 발생 시 무시
            }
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
                        anchor = Offset(0.5f, 0.5f), // 마커의 중앙을 앵커로 설정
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
        MarkerType.ATTRACTION -> android.graphics.Color.parseColor("#4285F4")      // 파란색 - 명소
        MarkerType.SHOP -> android.graphics.Color.parseColor("#FF9800")           // 주황색 - 가게
        MarkerType.RESTAURANT -> android.graphics.Color.parseColor("#F44336")     // 빨간색 - 음식점
        MarkerType.FESTIVAL -> android.graphics.Color.parseColor("#E91E63")        // 핑크색 - 축제
        MarkerType.ACCOMMODATION -> android.graphics.Color.parseColor("#9C27B0")   // 보라색 - 숙소
        MarkerType.MARKET -> android.graphics.Color.parseColor("#4CAF50")          // 녹색 - 시장
        MarkerType.TRAIN -> android.graphics.Color.parseColor("#00BCD4")           // 청록색 - 기차
        MarkerType.CUSTOM -> android.graphics.Color.parseColor("#757575")          // 회색 - 기타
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
 커스텀 번호 마커 생성 함수 - 원형
 */
private fun createCustomNumberedMarker(
    context: Context,
    marker: TravelMarker,
    isSelected: Boolean,
    density: Float
): BitmapDescriptor {
    // 마커 크기 설정 (작게)
    val size = if (isSelected) (44 * density).toInt() else (36 * density).toInt()
    val textSize = if (isSelected) (14 * density) else (12 * density)

    // 마커 타입별 색상 설정
    val backgroundColor = when (marker.type) {
        MarkerType.ATTRACTION -> android.graphics.Color.parseColor("#4285F4")      // 파란색 - 명소
        MarkerType.SHOP -> android.graphics.Color.parseColor("#FF9800")           // 주황색 - 가게
        MarkerType.RESTAURANT -> android.graphics.Color.parseColor("#F44336")     // 빨간색 - 음식점
        MarkerType.FESTIVAL -> android.graphics.Color.parseColor("#E91E63")        // 핑크색 - 축제
        MarkerType.ACCOMMODATION -> android.graphics.Color.parseColor("#9C27B0")   // 보라색 - 숙소
        MarkerType.MARKET -> android.graphics.Color.parseColor("#4CAF50")          // 녹색 - 시장
        MarkerType.TRAIN -> android.graphics.Color.parseColor("#00BCD4")           // 청록색 - 기차
        MarkerType.CUSTOM -> android.graphics.Color.parseColor("#757575")          // 회색 - 기타
    }

    // 선택된 마커는 더 밝은 색상
    val finalBackgroundColor = if (isSelected) {
        adjustColorBrightness(backgroundColor, 1.3f)
    } else {
        backgroundColor
    }

    // 비트맵 생성
    val bitmap = Bitmap.createBitmap(size, size + (4 * density).toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint().apply {
        isAntiAlias = true
    }

    // 그림자 그리기
    paint.color = android.graphics.Color.argb(80, 0, 0, 0)
    canvas.drawCircle(
        size / 2f,
        size / 2f + (2 * density),
        (size / 2f) - (2 * density),
        paint
    )

    // 외곽선 그리기
    paint.color = android.graphics.Color.WHITE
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
        MarkerType.ACCOMMODATION -> "🏨"
        else -> marker.number?.toString() ?: "•"
    }

    // 텍스트 중앙 정렬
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
        paint.strokeWidth = 3 * density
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
 * 에어비앤비 스타일 말풍선 마커 생성 함수 (흰색 배경 + 컬러 테두리/텍스트)
 */
private fun createAnimatedPlaceMarker(
    context: Context,
    marker: TravelMarker,
    isSelected: Boolean,
    density: Float
): BitmapDescriptor {
    // 마커 타입별 색상 및 아이콘 설정
    val (accentColor, iconEmoji) = when (marker.type) {
        MarkerType.ATTRACTION -> Pair(android.graphics.Color.parseColor("#4285F4"), "🏛️")      // 파란색 - 명소
        MarkerType.SHOP -> Pair(android.graphics.Color.parseColor("#FF9800"), "🛍️")           // 주황색 - 가게
        MarkerType.RESTAURANT -> Pair(android.graphics.Color.parseColor("#F44336"), "🍽️")     // 빨간색 - 음식점
        MarkerType.FESTIVAL -> Pair(android.graphics.Color.parseColor("#E91E63"), "🎪")        // 핑크색 - 축제
        MarkerType.ACCOMMODATION -> Pair(android.graphics.Color.parseColor("#9C27B0"), "🏨")   // 보라색 - 숙소
        MarkerType.MARKET -> Pair(android.graphics.Color.parseColor("#4CAF50"), "🏪")          // 녹색 - 시장
        MarkerType.TRAIN -> Pair(android.graphics.Color.parseColor("#00BCD4"), "🚄")           // 청록색 - 기차
        MarkerType.CUSTOM -> Pair(android.graphics.Color.parseColor("#757575"), "📍")          // 회색 - 기타
    }

    // 텍스트 처리 (길면 자르기)
    val maxTextLength = 8
    val displayText = if (marker.title.length > maxTextLength) {
        marker.title.take(maxTextLength - 3) + "..."
    } else {
        marker.title
    }

    // 텍스트 크기 측정을 위한 임시 페인트
    val tempTextPaint = Paint().apply {
        isAntiAlias = true
        textSize = 12 * density
        typeface = Typeface.DEFAULT_BOLD
    }
    
    val textBounds = Rect()
    tempTextPaint.getTextBounds(displayText, 0, displayText.length, textBounds)
    
    // 마커 크기 계산
    val iconSize = (16 * density).toInt()
    val padding = (12 * density).toInt()
    val textWidth = textBounds.width()
    val contentWidth = iconSize + textWidth + (padding / 2) // 아이콘과 텍스트 사이 간격
    val markerWidth = contentWidth + padding * 2 // 양쪽 패딩
    val markerHeight = (32 * density).toInt()
    val tailHeight = (8 * density).toInt() // 말풍선 꼬리 높이
    
    // 선택된 마커는 크기 증가
    val finalWidth = if (isSelected) (markerWidth * 1.1f).toInt() else markerWidth
    val finalHeight = if (isSelected) ((markerHeight + tailHeight) * 1.1f).toInt() else (markerHeight + tailHeight)

    // 비트맵 생성 (그림자 공간 포함)
    val shadowOffset = (4 * density).toInt()
    val bitmap = Bitmap.createBitmap(
        finalWidth + shadowOffset, 
        finalHeight + shadowOffset, 
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)

    val paint = Paint().apply {
        isAntiAlias = true
    }

    // 말풍선 메인 사각형 영역
    val mainRect = RectF(
        shadowOffset / 2f, 
        shadowOffset / 2f, 
        finalWidth - shadowOffset / 2f, 
        markerHeight - shadowOffset / 2f
    )

    // 말풍선 꼬리를 포함한 전체 패스 생성
    val bubblePath = android.graphics.Path().apply {
        // 메인 둥근 사각형
        addRoundRect(mainRect, 8 * density, 8 * density, android.graphics.Path.Direction.CW)
        
        // 말풍선 꼬리 (밑에 가운데 뾰족한 부분)
        val centerX = mainRect.centerX()
        val tailWidth = 12 * density
        moveTo(centerX - tailWidth / 2, mainRect.bottom)
        lineTo(centerX, mainRect.bottom + tailHeight)
        lineTo(centerX + tailWidth / 2, mainRect.bottom)
        close()
    }

    // 선택된 마커에만 글로우 효과 추가
    if (isSelected) {
        paint.color = android.graphics.Color.argb(60, 
            android.graphics.Color.red(accentColor), 
            android.graphics.Color.green(accentColor), 
            android.graphics.Color.blue(accentColor)
        )
        paint.maskFilter = android.graphics.BlurMaskFilter(6 * density, android.graphics.BlurMaskFilter.Blur.OUTER)
        canvas.drawPath(bubblePath, paint)
        paint.maskFilter = null
    }

    // 그림자 그리기
    val shadowPath = android.graphics.Path(bubblePath)
    shadowPath.offset(2 * density, 2 * density)
    paint.color = android.graphics.Color.argb(80, 0, 0, 0)
    canvas.drawPath(shadowPath, paint)

    // 메인 배경 그리기 (흰색)
    paint.color = android.graphics.Color.WHITE
    canvas.drawPath(bubblePath, paint)

    // 테두리 그리기 (원래 색상)
    paint.color = accentColor
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = if (isSelected) 3 * density else 2 * density
    canvas.drawPath(bubblePath, paint)
    paint.style = Paint.Style.FILL

    // 아이콘과 텍스트를 합친 영역을 가운데 정렬하기 위한 계산
    val contentStartX = mainRect.centerX() - (contentWidth / 2f)

    // 아이콘 그리기
    val iconPaint = Paint().apply {
        isAntiAlias = true
        textSize = 14 * density
        textAlign = Paint.Align.LEFT
    }

    val iconX = contentStartX
    val iconY = mainRect.centerY() + (5 * density)
    canvas.drawText(iconEmoji, iconX, iconY, iconPaint)

    // 텍스트 그리기 (원래 색상)
    val textPaint = Paint().apply {
        isAntiAlias = true
        color = accentColor
        textSize = 12 * density
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.LEFT
    }

    val textX = contentStartX + iconSize + (padding / 2f)
    val textY = mainRect.centerY() + (4 * density)
    canvas.drawText(displayText, textX, textY, textPaint)

    return BitmapDescriptorFactory.fromBitmap(bitmap)
}


