package com.codemon.sulrail.train.application.result;

import com.codemon.sulrail.train.domain.Station;

import java.util.List;

public record AllStationResult(
        List<AllStationResult.StationResult> stations
) {
    public record StationResult(
            String stationCode,
            String stationName,
            String regionCode) {
        public static StationResult from(Station station) {
            return new StationResult(
                    station.getCode(),
                    station.getName(),
                    station.getRegion() != null ?  station.getRegion().getCode() : null
            );
        }
    }
}