package com.codemon.sulrail.feature.stamp.application.result;

import com.codemon.sulrail.feature.train.domain.Station;

public record CreateStampResult(
        Long stationId,
        String stationName
) {
    public static CreateStampResult of(boolean success, Station station) {
        if (station == null) {
            return new CreateStampResult(null,null);
        }
        return new CreateStampResult(station.getId(), station.getName());
    }
}
