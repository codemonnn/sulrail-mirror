package com.codemon.sulrail.feature.stamp.presentation.response;

import com.codemon.sulrail.feature.stamp.application.result.StampResult;

import java.util.List;

public record StampResponse(
        boolean success,
        int myStampCount,
        int totalStampCount,
        List<StampReadResult> stamps
) {
    public static StampResponse from(StampResult result) {
        List<StampReadResult> list = result.stamps().stream()
                .map(s -> new StampReadResult(s.stationId(), s.stationName(), s.image(), s.count()))
                .toList();

        return new StampResponse(true,result.myStampCount(), result.totalStampCount(), list);
    }

    public record StampReadResult(
            Long stationId,
            String stationName,
            String image,
            Integer count
    ) { }
}
