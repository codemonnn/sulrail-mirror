package com.codemon.sulrail.stamp.presentation.response;

import com.codemon.sulrail.stamp.application.result.StampCountResult;

public record StampCountResponse(
        boolean success,
        int totalStampCount,
        int myStampCount
) {
    public static StampCountResponse from(StampCountResult result) {
        return new StampCountResponse(
                result.success(),
                result.totalStampCount(),
                result.myStampCount()
        );
    }
}
