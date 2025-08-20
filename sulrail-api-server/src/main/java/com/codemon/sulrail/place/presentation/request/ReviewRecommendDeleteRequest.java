package com.codemon.sulrail.place.presentation.request;

import com.codemon.sulrail.place.application.command.ReviewRecommendCommand;

public record ReviewRecommendDeleteRequest(

) {
    public ReviewRecommendCommand toCommand(Long reviewId) {
        return new ReviewRecommendCommand(reviewId);
    }
}
