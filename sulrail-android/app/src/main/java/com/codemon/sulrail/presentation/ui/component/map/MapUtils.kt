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
                cameraPositionState.animate(update)
                return
            }
            
            // 패딩 값을 작게 조정하여 뷰 크기 문제 방지
            val safePadding = minOf(padding, 50)
            val update = CameraUpdateFactory.newLatLngBounds(bounds, safePadding)
            cameraPositionState.animate(update)
        } catch (e: Exception) {
            // 오류 발생 시 첫 번째 마커 위치로 이동
            if (markers.isNotEmpty()) {
                val update = CameraUpdateFactory.newLatLngZoom(markers[0].position, 12f)
                cameraPositionState.animate(update)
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
        cameraPositionState.animate(update)
    }

    // 경로 생성 (실제로는 Google Directions API 사용)
    fun createRoute(
        start: LatLng,
        end: LatLng,
        waypoints: List<LatLng> = emptyList()
    ): List<LatLng> {
        // 실제 구현에서는 Google Directions API 호출
        // 여기서는 단순한 직선 경로 반환
        val points = mutableListOf<LatLng>()
        points.add(start)
        points.addAll(waypoints)
        points.add(end)
        return points
    }
}