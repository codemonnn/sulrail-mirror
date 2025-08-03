package com.codemon.sulrail.place.presentation.response;

public record PlaceDetailResponse(
        String name,
        String image,
        String address,
        String startTime,
        String endTime,
        Double latitude,
        Double longitude
) {
}
