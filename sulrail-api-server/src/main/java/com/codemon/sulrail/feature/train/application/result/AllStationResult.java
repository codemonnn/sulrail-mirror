package com.codemon.sulrail.feature.train.application.result;

import com.codemon.sulrail.feature.train.domain.Station;

import java.util.List;

public record AllStationResult(
        List<AllStationResult.StationResult> stations
) {
    public record StationResult(
            Long id,
            String stationCode,
            String stationName
           ) {
        public static StationResult from(Station station) {
            return new StationResult(
                    station.getId(),
                    station.getCode(),
                    station.getName()
            );
        }
    }
}