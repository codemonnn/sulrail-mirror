package com.codemon.sulrail.train.application.result;

import java.util.List;

public record AllStationResult(
    List<AllStationResult.Station> stations
) {
    public static record Station(
            String stationCode,
            String stationName,
            String regionCode) {}
}
