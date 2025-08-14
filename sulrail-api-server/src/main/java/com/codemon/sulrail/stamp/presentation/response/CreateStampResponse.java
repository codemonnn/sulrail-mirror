package com.codemon.sulrail.stamp.presentation.response;

import com.codemon.sulrail.stamp.application.result.CreateStampResult;

public record CreateStampResponse(
        boolean success,
        Long stationId,
        String stationName
) {
    public static CreateStampResponse from(CreateStampResult result){
        return new CreateStampResponse(
                result.success(),
                result.stationId(),
                result.stationName()
        );
    }
}
