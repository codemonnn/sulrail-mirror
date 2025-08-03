package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.presentation.response.PlaceCategoryResponse;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import com.codemon.sulrail.region.presentation.response.RegionResponse;

public record PlaceDetailResult(
        RegionResponse region,
        PlaceCategoryResponse placeCategory,
        PlaceDetailResponse place
) {
}
