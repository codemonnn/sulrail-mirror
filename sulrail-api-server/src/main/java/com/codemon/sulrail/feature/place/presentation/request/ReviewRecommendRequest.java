package com.codemon.sulrail.feature.place.presentation.request;

import com.codemon.sulrail.feature.place.application.command.ReviewRecommendCommand;

public record ReviewRecommendRequest(

) {
    public ReviewRecommendCommand toCommand(Long reviewId) {
        return new ReviewRecommendCommand(reviewId);
    }
}
