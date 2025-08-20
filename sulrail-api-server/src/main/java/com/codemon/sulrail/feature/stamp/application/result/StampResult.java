package com.codemon.sulrail.feature.stamp.application.result;

import java.util.List;

public record StampResult(
        int myStampCount,
        int totalStampCount,
        List<StampReadResult> stamps
) {
    public record StampReadResult(
            Long stationId,
            String stationName,
            String image,
            Integer count
    ){ }
}
