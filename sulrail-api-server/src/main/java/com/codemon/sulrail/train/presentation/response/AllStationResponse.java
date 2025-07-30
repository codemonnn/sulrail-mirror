package com.codemon.sulrail.train.presentation.response;

import java.util.List;

public record AllStationResponse(
        Boolean success,
        List<StationResponse> stations
) {
}
