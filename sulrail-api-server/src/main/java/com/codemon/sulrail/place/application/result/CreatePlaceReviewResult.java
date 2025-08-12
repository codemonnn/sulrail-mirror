package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.domain.OcrFailReason;

public record CreatePlaceReviewResult(
        boolean verified,
        OcrFailReason reason
) {
    public static CreatePlaceReviewResult of(boolean verified, OcrFailReason reason) {
        return new CreatePlaceReviewResult(verified, reason);
    }
}
