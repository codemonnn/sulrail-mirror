package com.codemon.sulrail.presentation.ui.component.map

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.CameraPositionState

object MapUtils {

    // 마커들을 모두 포함하는 카메라 뷰로 이동
    suspend fun fitBounds(
        cameraPositionState: CameraPositionState,
        markers: List<TravelMarker>,
        padding: Int = 100
    ) {
        if (markers.isEmpty()) return

        try {
            val boundsBuilder = LatLngBounds.Builder()
            markers.forEach { marker ->
                boundsBuilder.include(marker.position)
            }

            val bounds = boundsBuilder.build()
            
            // 마커가 하나만 있을 때는 특정 줌 레벨로 이동
            if (markers.size == 1) {
                val update = CameraUpdateFactory.newLatLngZoom(markers[0].position, 15f)
                try {
                    cameraPositionState.animate(update)
                } catch (e: Exception) {
                    android.util.Log.w("MapUtils", "Camera animation failed", e)
                }
                return
            }
            
            // 패딩 값을 작게 조정하여 뷰 크기 문제 방지
            val safePadding = minOf(padding, 50)
            
            // DateSelectorHeader가 지도 위에 오버레이되므로 상단에 더 많은 여백 필요
            val latDelta = (bounds.northeast.latitude - bounds.southwest.latitude) * 0.15
            val adjustedBounds = LatLngBounds.Builder()
                .include(LatLng(bounds.southwest.latitude - latDelta * 0.3, bounds.southwest.longitude))
                .include(LatLng(bounds.northeast.latitude + latDelta * 2.0, bounds.northeast.longitude))
                .build()
            
            val update = CameraUpdateFactory.newLatLngBounds(adjustedBounds, safePadding)
            try {
                cameraPositionState.animate(update)
            } catch (e: Exception) {
                android.util.Log.w("MapUtils", "Camera bounds animation failed", e)
            }
        } catch (e: Exception) {
            // 오류 발생 시 첫 번째 마커 위치로 이동
            if (markers.isNotEmpty()) {
                val update = CameraUpdateFactory.newLatLngZoom(markers[0].position, 12f)
                try {
                    cameraPositionState.animate(update)
                } catch (e: Exception) {
                    android.util.Log.w("MapUtils", "Fallback camera animation failed", e)
                }
            }
        }
    }

    // 특정 위치로 카메라 이동
    suspend fun moveToLocation(
        cameraPositionState: CameraPositionState,
        position: LatLng,
        zoom: Float = 15f
    ) {
        val update = CameraUpdateFactory.newLatLngZoom(position, zoom)
        try {
            cameraPositionState.animate(update)
        } catch (e: Exception) {
            android.util.Log.w("MapUtils", "Move to location animation failed", e)
        }
    }

    // 경로 생성 (실제로는 Google Directions API 사용)
    fun createRoute(
        start: LatLng,
        end: LatLng,
        waypoints: List<LatLng> = emptyList()
    ): List<LatLng> {
        val points = mutableListOf<LatLng>()
        points.add(start)
        points.addAll(waypoints)
        points.add(end)
        return points
    }
}