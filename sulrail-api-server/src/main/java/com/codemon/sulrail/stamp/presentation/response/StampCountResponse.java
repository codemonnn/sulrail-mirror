package com.codemon.sulrail.stamp.presentation.response;

import com.codemon.sulrail.stamp.application.result.StampCountResult;

public record StampCountResponse(
        boolean success,
        int totalStampCount,
        int myStampCount
) {
    public static StampCountResponse from(StampCountResult result) {
        return new StampCountResponse(
                true,
                result.totalStampCount(),
                result.myStampCount()
        );
    }
}
