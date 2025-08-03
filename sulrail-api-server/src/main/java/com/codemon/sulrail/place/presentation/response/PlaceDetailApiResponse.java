package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.region.presentation.response.RegionResponse;

public record PlaceDetailApiResponse(
        boolean success,
        PlaceDetailResult result
) {
}
