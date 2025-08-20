package com.codemon.sulrail.feature.train.presentation.response;

import java.util.List;

public record AllStationResponse(
        Boolean success,
        List<AllStationResponse.Station> stations
) {
    public record Station(
            Long id,
            String stationCode,
            String stationName
    ) {
    }
}
