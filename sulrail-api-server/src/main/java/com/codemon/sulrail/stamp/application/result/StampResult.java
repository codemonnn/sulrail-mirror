package com.codemon.sulrail.stamp.application.result;

import java.util.List;

public record StampResult(
        List<StampReadResult> stamps
) {
    public record StampReadResult(
            Long stationId,
            String stationName,
            String image,
            Integer count
    ){ }
}
