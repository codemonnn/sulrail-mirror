package com.codemon.sulrail.train.presentation.response;

import java.util.List;

public record AllStationResponse(
        Boolean success,
        List<AllStationResponse.StationResponse> stations
) {
    public record StationResponse(
            String stationCode,
            String stationName,
            String regionCode
    ) {
    }
}
