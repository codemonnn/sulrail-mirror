package com.codemon.sulrail.stamp.application.result;

import com.codemon.sulrail.train.domain.Station;

public record CreateStampResult(
        boolean success,
        Long stationId,
        String stationName
) {
    public static CreateStampResult of(boolean success, Station station) {
        if (station == null) {
            return new CreateStampResult(success,null,null);
        }
        return new CreateStampResult(success, station.getId(), station.getName());
    }
}
