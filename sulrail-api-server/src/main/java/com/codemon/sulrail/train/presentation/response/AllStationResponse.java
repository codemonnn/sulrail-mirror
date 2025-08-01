package com.codemon.sulrail.train.presentation.response;

import java.util.List;

public record AllStationResponse(
        Boolean success,
        List<AllStationResponse.Station> stations
) {
    public record Station(
            String stationCode,
            String stationName,
            String regionCode
    ) {
    }
}
