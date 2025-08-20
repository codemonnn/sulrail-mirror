package com.codemon.sulrail.feature.place.application.result;

import com.codemon.sulrail.feature.place.domain.OcrFailReason;

public record CreatePlaceReviewResult(
        boolean verified,
        OcrFailReason reason
) {
    public static CreatePlaceReviewResult of(boolean verified, OcrFailReason reason) {
        return new CreatePlaceReviewResult(verified, reason);
    }
}
