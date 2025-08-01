package com.codemon.sulrail.train.application.result;

import java.util.List;

public record AllStationResult(
    List<AllStationResult.Station> stations
) {
    public record Station(
            String stationCode,
            String stationName,
            String regionCode) {}
}
