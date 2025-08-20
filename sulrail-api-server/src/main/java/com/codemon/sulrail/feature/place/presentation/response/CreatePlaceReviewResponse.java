package com.codemon.sulrail.feature.place.presentation.response;

import com.codemon.sulrail.feature.place.domain.OcrFailReason;
import com.codemon.sulrail.feature.place.application.result.CreatePlaceReviewResult;

public record CreatePlaceReviewResponse(
        boolean success,
        boolean verified,
        String ocrReasonCode,
        String ocrReasonMessage
) {
    public static CreatePlaceReviewResponse from(CreatePlaceReviewResult  result) {
        OcrFailReason reason = result.reason();
        return new CreatePlaceReviewResponse(
                true,
                result.verified(),
                reason == null ? null : reason.name(),
                reason == null ? null : reason.getMessage()
        );
    }
}