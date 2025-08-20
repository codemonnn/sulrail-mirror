package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.CreatePlaceReviewResult;
import com.codemon.sulrail.place.domain.OcrFailReason;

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